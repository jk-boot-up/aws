# Lambda

**Lambda runs your code only when something happens. In between, there is no computer waiting, and nothing to pay for it.**

**Without an AWS account:** works well. The code runs in the image that Amazon itself publishes for Lambda. What is missing is Amazon's part around it: starting more copies, permissions, and the bill.

## The story

In a small hotel, somebody rings the bell at three in the morning. No porter sits at the desk all night. When the bell rings, one gets up, puts on his jacket, and helps. If nobody rings for a while, he goes back to sleep, and forgets who was there.

| In the story | What it shows |
| --- | --- |
| A bell at night | a function, called with an event |
| The porter stays awake for a while | the cold start, and a copy that is used again |
| Two bells at the same time | one copy for each call at the same moment, and none knows the other |
| A wish that cannot be granted | an error harms only one call |
| A story that takes too long | the time limit, and what is lost with it |
| What the night costs | paying for memory and time, not for waiting |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. It is also on the [website](https://jk-boot-up.github.io/aws/).

## What this version cannot show you

| On your computer | At AWS |
| --- | --- |
| The second porter comes because this program starts a second container. | Lambda starts as many copies as are needed by itself, up to a limit for your account. |
| Getting dressed counts towards the time limit. That is why the limit here is ten seconds. | Starting up has a limit of its own, and the time limit of the function begins afterwards. |
| A porter stays awake until the program ends. | A copy that is not needed disappears after some time. Nobody promises when. |
| The program rings the bell itself, with an ordinary web request. | Something at AWS rings: a new file in S3, a message in a queue, a request at the API Gateway, a clock. |
| Nobody asks what the function may do. | Every function has a role, and may only do what the [notes](../../basics/iam/) of that role allow. |
| The gigabyte-seconds are calculated by this program. | They are measured, and every call is counted too. The [price list](https://aws.amazon.com/lambda/pricing/) says what they cost, and how many are free each month. |

## Good to know

Do not keep anything important in the porter's head. What must stay belongs in a database or in S3. But use his head for what is slow to prepare, such as a connection: then only the first guest waits.

Events that nobody waits for are tried again when something goes wrong, so the same event can come twice. Doing something twice must do no harm, see [Idempotency](https://github.com/jk-boot-up/backend-infra/tree/main/concepts/idempotency/).

Every function has a longest time that it may run. By now that is [half an hour](https://docs.aws.amazon.com/lambda/latest/dg/configuration-timeout.html) for an ordinary function, and it used to be less. For longer work, or for a program that is busy all day, Lambda is the wrong tool. A container is simpler then, and often cheaper. For Java, the start is the slowest part; SnapStart helps by keeping a picture of a porter who is already dressed.

The function is an ordinary class, [`Porter`](src/main/java/com/jk/explore/aws/lambda/Porter.java), and the quick tests call it without Lambda.

## Run

Docker must be running. The program starts one or two copies of [Amazon's image for Lambda with Java](https://gallery.ecr.aws/lambda/java). Each gets 256 MB at most, can only be reached from this computer, and is removed at the end. The first download is about 130 MB.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # the whole story, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
