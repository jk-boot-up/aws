# Private buckets

**A bucket in S3 is closed from the start. Almost every famous leak happened because somebody opened it too wide.**

**Without an AWS account:** who may read is really checked. But the most important protection of the real AWS, the public access block, has no effect in the stand-in, and nothing is really encrypted.

## The story

An inventor rents a vault for drawings, leaflets and contracts. Everybody may read the leaflets. The drawing of the flying bicycle must not be seen by anybody.

| In the story | What it shows |
| --- | --- |
| Closed from the start | a new bucket is private |
| A window for one shelf | a bucket policy for one folder |
| The window that was too wide | how a leak happens, and a check before the change |
| A lock on every drawer | encryption with your own key |
| Not even the inventor | Object Lock: what has to be kept cannot be deleted |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. It is also on the [website](https://jk-boot-up.github.io/aws/).

## What this version cannot show you

| On your computer | At AWS |
| --- | --- |
| The note "everybody may read" works at once. | It would be refused. A new bucket has the [public access block](https://docs.aws.amazon.com/AmazonS3/latest/userguide/access-control-block-public-access.html) switched on, and somebody has to remove it on purpose. |
| That block can be switched on in the stand-in too, but it does not block anything. So the story does not show it. | It is the best protection against the mistake in this story. Switch it on for the whole account. |
| The label says "encrypted with your key", but the stand-in stores everything readable in its memory. | Everything is really encrypted, even if you do not ask for it. With your own key, reading also needs a permission for the key. |
| A locked contract is refused to everybody, but it disappears with the stand-in when the program ends. | In this strict mode, nobody can delete it before the date, not even the owner of the account. And it costs money until then, so try it with one day first. |
| Nobody writes down who has read what. | CloudTrail and the access logs can record it. |

## Good to know

To show leaflets to the whole world, put [CloudFront](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/private-content-restricting-access-to-s3.html) in front of a bucket that stays closed. Then no window is needed at all. To show one drawing to one person, use a link that expires, as in the [first story about S3](https://github.com/jk-boot-up/backend-infra/tree/main/storage/s3).

The check in [`BucketPolicy`](src/main/java/com/jk/explore/aws/privatebuckets/BucketPolicy.java) is only a small example of an idea: look at a note before it is hung up. At AWS, the Access Analyzer does this properly.

Who in your own company may read is decided by [IAM](../iam/).

## Run

Docker must be running. The program starts [Moto](https://github.com/getmoto/moto), a free stand-in for AWS. It gets 200 MB at most, can only be reached from this computer, and is removed at the end.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # the whole story, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
