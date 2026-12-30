# Step Functions

**Step Functions follows a plan with many steps, remembers which ones are done, and knows what to do when one goes wrong.**

**Without an AWS account:** works well. The stand-in really follows the plan, with all its branches, repetitions and waiting. How long a plan can wait, and what it costs, cannot be seen.

## The story

A family moves house. Rooms are packed, perhaps there is a piano, the lift is broken, and the new neighbour has to sign for the parking space. The plan hangs on the door, and every finished step is ticked off.

| In the story | What it shows |
| --- | --- |
| A plan on the door | a state machine, written as a file |
| All rooms at the same time | a step for every item in a list |
| A piano, or not | a choice |
| The lift is broken | trying again, and a plan B |
| Waiting for a signature | a plan that waits for a person, without a computer waiting too |
| The diary of the move | the history of every step |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. It is also on the [website](https://jk-boot-up.github.io/aws/).

## What this version cannot show you

| On your computer | At AWS |
| --- | --- |
| The first thing this program does is to switch the engine on (`runWorkflows`). Without that, the stand-in only pretends that a plan has run. | There is nothing to switch on. |
| The lift is a table that does not exist. So the step really fails, but always in the same way. | Steps fail in all kinds of ways, and most of them only sometimes. There is a test service for playing mistakes for one step. |
| The neighbour is this program, and signs at once. | A plan can wait up to a year for a signature. Waiting costs nothing. |
| The boxes and letters go to stand-ins for DynamoDB and SQS. | A step can use almost every service at AWS, and most often it calls a Lambda function. |
| Every step is allowed. | The plan has a role, and may only do what the [notes](../../basics/iam/) of that role allow. |
| Steps are free. | Every step from one box to the next is counted and [paid for](https://aws.amazon.com/step-functions/pricing/). For very many short plans there is a cheaper kind, called Express. |

## Good to know

The plan is in [`src/main/resources/moving-house.asl.json`](src/main/resources/moving-house.asl.json), and you can read it like a list. The quick tests check it without running it: does every arrow lead to a step that exists?

A step can be tried again, so it can also happen twice. That must do no harm. And if something cannot be finished, the plan should also say how to undo what is done already: that is the idea of a [Saga](https://github.com/jk-boot-up/backend-infra/tree/main/concepts/saga).

If the plan has only two or three steps, a few lines of code are simpler. If you want to write long plans in Java instead of in a file, look at [Temporal](https://github.com/jk-boot-up/backend-infra/tree/main/workflows/temporal).

## Run

Docker must be running. The program starts [Moto](https://github.com/getmoto/moto), a free stand-in for AWS. It gets 300 MB at most, can only be reached from this computer, and is removed at the end.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # the whole story, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
