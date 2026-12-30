package com.jk.explore.aws.contest;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Map;
import software.amazon.awssdk.awscore.client.builder.AwsClientBuilder;
import software.amazon.awssdk.awscore.client.builder.AwsSyncClientBuilder;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
import software.amazon.awssdk.services.eventbridge.EventBridgeClient;
import software.amazon.awssdk.services.s3.S3Client;

/**
 * The function. It runs inside Amazon's Lambda runtime, wakes up for every letter, looks at the picture, writes it down, and
 * tells everybody who wants to know. The clients are made once, and stay as long as this copy is awake.
 */
public final class Reception implements RequestHandler<Map<String, Object>, String> {

    private static final ObjectMapper JSON = new ObjectMapper();

    private final S3Client photos = client(S3Client.builder().forcePathStyle(true));
    private final DynamoDbClient entries = client(DynamoDbClient.builder());
    private final EventBridgeClient bell = client(EventBridgeClient.builder());

    @Override
    @SuppressWarnings("unchecked")
    public String handleRequest(Map<String, Object> letters, Context context) {
        for (Map<String, Object> letter : (List<Map<String, Object>>) letters.get("Records")) {
            for (JsonNode upload : read((String) letter.get("body")).path("Records")) {     // A greeting from S3 has no records.
                take(upload.at("/s3/bucket/name").asText(), Picture.realName(upload.at("/s3/object/key").asText()));
            }
        }
        return "done";
    }

    private void take(String bucket, String key) {
        Picture picture = Picture.lookAt(key, photos.getObjectAsBytes(g -> g.bucket(bucket).key(key)).asUtf8String());
        try {
            entries.putItem(p -> p.tableName(System.getenv("ENTRIES")).conditionExpression("attribute_not_exists(photo)")
                    .item(Map.of("photo", text(key), "owner", text(picture.owner()), "name", text(picture.cat()))));
        } catch (ConditionalCheckFailedException knownAlready) {
            return;     // The same letter a second time: nothing to do, and nobody has to be told again.
        }
        bell.putEvents(e -> e.entries(news -> news.source("cat.contest").detailType("new cat").detail(json(Map.of("cat", picture.cat())))));
    }

    /** At AWS, the last lines are not needed: the address, the region and the keys of the role are there already. */
    private static <B extends AwsClientBuilder<B, C> & AwsSyncClientBuilder<B, C>, C> C client(B builder) {
        return builder.httpClient(UrlConnectionHttpClient.create()).endpointOverride(URI.create(System.getenv("CLOUD"))).build();
    }

    private static AttributeValue text(String value) {
        return AttributeValue.fromS(value);
    }

    private static JsonNode read(String text) {
        try {
            return JSON.readTree(text);
        } catch (IOException unreadable) {
            throw new IllegalArgumentException("a letter that nobody can read", unreadable);
        }
    }

    private static String json(Map<String, String> content) {
        try {
            return JSON.writeValueAsString(content);
        } catch (IOException impossible) {
            throw new IllegalStateException(impossible);
        }
    }
}
