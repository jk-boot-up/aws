# API Gateway

**API Gateway is one front door for many small programs: it finds the right one, checks who is coming, and keeps crowds away.**

**Without an AWS account:** works partly. The plan of the gate is written with Amazon's own library, but the stand-in lets nobody through. So a small class in this project plays the gate, and follows the plan.

## The story

Behind the walls of an old castle live a smith, a baker, a potter and a treasurer. None of them wants to stand at the road. So there is one gate, with a gatekeeper who knows the way to everybody, looks at passes, and stops a whole coach from storming into the bakery.

| In the story | What it shows |
| --- | --- |
| One gate for the whole castle | one address, and routes to several functions |
| Nobody of that name | a request without a route never reaches a function |
| A note for the craftsman | the event that a function receives |
| Only with a pass | an authorizer: who are you, and may you? |
| A whole coach full of guests | throttling, with a rate and a burst |
| A craftsman has a bad day | an error stays inside |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. It is also on the [website](https://jk-boot-up.github.io/aws/).

## What this version cannot show you

| On your computer | At AWS |
| --- | --- |
| The gate is the class [`Gate`](src/main/java/com/jk/explore/aws/apigateway/Gate.java), a small web server in this program. It reads routes, passes and limits from the stand-in. | The gate is a service of Amazon. You only write the plan. |
| The craftsmen are ordinary Java objects in the same program. | They are usually [Lambda](../lambda/) functions, each with a time limit. The gate waits [30 seconds](https://docs.aws.amazon.com/apigateway/latest/developerguide/http-api-quotas.html) at most. |
| The limit for the bakery is exact: three guests, and not one more. | Limits are [a target, and not a promise](https://docs.aws.amazon.com/apigateway/latest/developerguide/http-api-throttling.html). Now and then somebody more gets through. There is also a limit for the whole account. |
| The pass is a word, and one line of Java looks at it. | The gate asks a function of yours, or checks a token by itself, for example one from [Cognito](../../security/cognito/). It can remember the answer for a while. |
| The address begins with `http://127.0.0.1`. | You get an address with `https` at once, and can use a name of your own. |
| Nobody checks whether the gate may wake up the smith. | Every function needs a [note](../../basics/iam/) that allows the gate to call it. If it is missing, the visitor only sees "Internal Server Error". |
| Nothing is counted. | Every request is counted and [paid for](https://aws.amazon.com/api-gateway/pricing/), also one that is refused by your own function. |

## Good to know

There are two kinds of gate. The **HTTP API**, shown here, is simple and cheaper. The **REST API** can do more: keys and limits for each customer, checking what is sent, remembering answers. [Amazon's comparison](https://docs.aws.amazon.com/apigateway/latest/developerguide/http-api-vs-rest.html) helps you choose. There is a third one for connections that stay open (WebSocket).

401 means "I do not know who you are", and 403 means "I know, but you may not". 429 means "not now". A polite program then waits a little before it asks again, see [Resilience4j](https://github.com/jk-boot-up/backend-infra/tree/main/resilience/resilience4j).

If there is only one function and no rules, you do not need a gate: a function can have a web address of its own. And if thousands of requests arrive all day long, a [load balancer](https://github.com/jk-boot-up/backend-infra/tree/main/concepts/load-balancing) is often cheaper.

The passing of requests is tested without Docker: [`RoutesTest`](src/test/java/com/jk/explore/aws/apigateway/RoutesTest.java) and [`BucketTest`](src/test/java/com/jk/explore/aws/apigateway/BucketTest.java).

## Run

Docker must be running. The program starts [Moto](https://github.com/getmoto/moto), a free stand-in for AWS. It gets 200 MB at most, can only be reached from this computer, and is removed at the end. The gate itself is part of the program.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # the whole story, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
