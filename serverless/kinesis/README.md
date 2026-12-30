# Kinesis

**Kinesis is a set of moving belts for data: writers put things on them all day, and many readers can follow, each at their own pace.**

**Without an AWS account:** works partly. Which belt a record lands on, the order, and reading again are real. Speed limits and changing the number of belts are not, so they are only explained.

## The story

At a city marathon, every runner has a chip in the shoe. Mats on the road notice who runs over them, and report it at once. The commentator wants to hear about it, the results team too, and in the evening the photo team.

| In the story | What it shows |
| --- | --- |
| Every time goes onto a belt | a stream with shards, and a partition key |
| In the right order | order is kept for one key, and not for all together |
| Two readers, one race | reading does not take anything away |
| A coffee break | a position to go on from, and what happens without one |
| A star in the race | a hot key, and why more shards do not help |
| The race once more | reading from the start, and how long data is kept |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. It is also on the [website](https://jk-boot-up.github.io/aws/).

## What this version cannot show you

| On your computer | At AWS |
| --- | --- |
| A belt takes as much as you like. | A shard takes [1,000 records or 1 MB a second](https://docs.aws.amazon.com/streams/latest/dev/service-sizes-and-limits.html). What is more is refused, and your program has to try again. |
| The story does not cut a belt in two, because the stand-in then goes on using the closed belt. [`BeltsTest`](src/test/java/com/jk/explore/aws/kinesis/BeltsTest.java) calculates it instead. | Belts can be cut and joined while the race is on. Or you choose the mode "on demand", and Amazon looks after the number of belts. |
| Every report arrives exactly once. | A report can [arrive twice](https://docs.aws.amazon.com/streams/latest/dev/kinesis-record-processor-duplicates.html), when a writer or a reader tries again. The class `Results` is ready for it. |
| The bookmark is a variable in this program. | Readers keep it in a safe place. Amazon's client library (KCL) uses a DynamoDB table for that, and shares the belts among several readers. A Lambda function does not have to do anything for it. |
| The program looks once, and everything is there already. | Readers ask again and again, or have the data brought to them (enhanced fan-out). It takes a moment to arrive. |
| A day passes in a millisecond, so nothing ever falls off the belt. | After 24 hours the data is gone. You can choose longer, up to a year, and [pay for it](https://aws.amazon.com/kinesis/data-streams/pricing/). Without "on demand" you also pay for every belt, whether it is used or not. |

## Good to know

Choose the key well. It decides what stays in order, and how evenly the belts are used. The number of the runner is good. The name of the city would be bad, because then everything lands on one belt.

A stream is not a queue. In a queue, a letter is gone when it has been dealt with, and it does not matter who takes it. For that, take [SQS](https://github.com/jk-boot-up/backend-infra/tree/main/messaging/sqs-sns). For telling many listeners that something has happened, [EventBridge](../eventbridge/) is simpler. Kinesis is good for a lot of data that never stops, and that several readers need in order.

The idea is the same as in [Kafka](https://github.com/jk-boot-up/backend-infra/tree/main/messaging/kafka). At AWS, there is Kafka too, called MSK. If you only want to put the data into S3, take Amazon Data Firehose, then you need no reader of your own.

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
