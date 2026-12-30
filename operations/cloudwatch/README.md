# CloudWatch

**CloudWatch collects numbers and diaries from everything you run, and rings a bell when something is wrong for too long.**

**Without an AWS account:** works partly. Numbers and diaries are really stored and searched. But no bell ever rings by itself, so a class in this project looks at the rule and decides.

## The story

In an old wine cellar, thermometers report every minute, and the staff write a diary. When it gets too warm, a bell wakes the owner. But if it rings each time somebody opens the door, soon nobody will get up for it.

| In the story | What it shows |
| --- | --- |
| A number every minute | metrics, dimensions, and why an average can hide something |
| When should the bell ring? | an alarm: 2 of 3 minutes |
| A warm night | the alarm state |
| The thermometer says nothing | missing data |
| The diary of the night | searching in logs |
| How long is it kept | retention |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. It is also on the [website](https://jk-boot-up.github.io/aws/).

## What this version cannot show you

| On your computer | At AWS |
| --- | --- |
| The class [`Watchman`](src/main/java/com/jk/explore/aws/cloudwatch/Watchman.java) reads the rule and decides. Then the program writes the result into the stand-in. | CloudWatch looks at every rule by itself, all the time, and sends a message (SNS), starts a function, or orders [more computers](../../servers/ec2/). |
| Two hours pass in a second. The thermometer is this program. | Most services report by themselves. Your own numbers cost a little. |
| If you ask without saying which room, the stand-in mixes all rooms. The program never does that. | You get nothing at all. Every combination of names is a number of its own. |
| The diary is only searched for a word. | You can also search in fields (`{ $.level = "ERROR" }`). There is a language for bigger questions, Logs Insights. |
| Everything that was reported is there at once. | It takes a moment. The last minute is often not complete yet. |
| Nothing gets old. | Numbers are kept for [15 months](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/cloudwatch_concepts.html), but only the newest ones for every minute. Diaries are kept [for ever](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/Working-with-log-groups-and-streams.html), if you do not say anything else, and you [pay](https://aws.amazon.com/cloudwatch/pricing/) for that. |

## Good to know

Wake somebody only if they can do something about it, right now. Everything else can wait until the morning.

Silence can mean three things, and you say which one in the rule: bad (`breaching`), fine (`notBreaching`), or "I do not know" (`missing`). [Amazon's page about it](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/alarms-and-missing-data.html) has examples. For a thermometer, silence is bad. For a list of errors, it is wonderful.

Set the time for each diary on the day you create it. This is the most often forgotten bill of all.

To follow one request through many programs, there is X-Ray. Who has changed something in your account stands in CloudTrail, and not here. The same ideas without AWS are in [Prometheus](https://github.com/jk-boot-up/backend-infra/tree/main/observability/prometheus), [Loki](https://github.com/jk-boot-up/backend-infra/tree/main/observability/loki) and [Alertmanager](https://github.com/jk-boot-up/backend-infra/tree/main/observability/alertmanager).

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
