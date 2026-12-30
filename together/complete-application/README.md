# A complete application

**Storage, letterboxes, a function, a table, a bell and permissions, all built from one plan and working together.**

**Without an AWS account:** works very well. The function runs in Amazon's own image for Lambda, and everything it talks to is the free stand-in. Only the small motor between the letterbox and the function is a class in this project.

## The story

A photo contest for cats. Pictures arrive in the morning, at night, and sometimes three at once. Nobody wants to sit at the door and wait. So every picture brings its own letter, the letter wakes the reception, and the reception writes the cat into a list and rings the bell for the jury.

| In the story | What it shows |
| --- | --- |
| One plan for everything | [CloudFormation](../../operations/cloudformation/) |
| A cat arrives | a file in [S3](../../basics/private-buckets/), a letter in SQS, a [function](../../serverless/lambda/), a line in DynamoDB, and news through [EventBridge](../../serverless/eventbridge/) |
| Many at once | a queue lets everybody go home at once |
| The same letter twice | at least once, and why the second time must not matter |
| That is not a cat | three tries, and then the box for difficult cases |
| No more than necessary | [permissions](../../basics/iam/) of the function |
| The list for the jury | the result |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. It is also on the [website](https://jk-boot-up.github.io/aws/).

## What this version cannot show you

| On your computer | At AWS |
| --- | --- |
| The class [`PostRoom`](src/main/java/com/jk/explore/aws/contest/PostRoom.java) takes the letters out of the box and wakes the function, one after the other, always the same copy. | [Lambda does it](https://docs.aws.amazon.com/lambda/latest/dg/with-sqs.html), usually up to ten letters at a time, and with more and more copies when there is a lot to do. You only say which box belongs to which function (event source mapping). |
| S3 tells the letterbox because the program says so once more. The stand-in skips this line of the plan. | The line in the plan is enough. |
| The function is not in the plan. The program starts it. | It belongs into the plan too, with its code in a bucket. |
| The function has a key, because the stand-in knows no other way. | It gets a role. There is no key that anybody could steal. |
| The program checks permissions only in one scene. Whether S3 may write into the letterbox is never checked. | Every step is checked, always. The two permissions for the letterboxes are in the plan because nothing would arrive without them. |
| A letter comes again after one second. | This time has to be longer than the function works. Amazon advises six times as long. |
| The pictures are lines of text, and "CAT" is written in front. | You could ask Rekognition what is on a photograph. |
| The name of the bucket is a simple one. | The name must be [unique in the whole world](../../basics/regions/), so `cat-contest-photos` is certainly taken. |

## Good to know

The plan is in [`contest.yaml`](src/main/resources/contest.yaml), and the permissions of the function are in [`reception-policy.json`](src/main/resources/reception-policy.json). A quick test makes sure that no star has crept in where everything would be allowed.

The function first writes the cat down, and then rings the bell. If it breaks exactly in between, the cat is in the list, but the jury never hears of it: the second time, the function sees that it knows the cat, and stops. For a contest that is fine. For money it is not. Then let the table itself tell the news (DynamoDB Streams), or see [Outbox](https://github.com/jk-boot-up/backend-infra/tree/main/concepts/outbox).

A space in the name of a file arrives as a plus sign in the letter. Almost everybody falls into this trap once, see `Picture.realName`.

If somebody has to look at the box for difficult cases, make a [bell](../../operations/cloudwatch/) for it. Otherwise nobody ever will.

Do not let the function write its result into the same bucket and folder that wakes it. It would wake itself, again and again, and the bill grows.

## Run

Docker must be running. The first start downloads two images: the free stand-in [Moto](https://docs.getmoto.org/) (300 MB of memory), and Amazon's image for Lambda (384 MB of memory). Both can only be reached from this computer, and are removed at the end.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # the whole story, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
