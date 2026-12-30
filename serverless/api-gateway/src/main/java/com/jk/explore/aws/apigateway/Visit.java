package com.jk.explore.aws.apigateway;

import java.util.Map;

/** What the gate tells a craftsman about a visitor. The names are those of the payload format 2.0 of API Gateway. */
record Visit(String routeKey, String rawPath, Map<String, String> pathParameters) {
}
