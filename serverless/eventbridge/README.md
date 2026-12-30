# EventBridge

**EventBridge is a bell for events: one side says what has happened, and rules decide who hears about it.**

**Without an AWS account:** works well. The rules really sort the events. How fast they arrive, and what happens when a listener is not there, cannot be seen.

## The story

A small town has one bell. The bell ringer rings when there is a wedding or a fire, and does not know who is listening: the newspaper, the fire brigade, and later a florist who has just opened.

| In the story | What it shows |
| --- | --- |
| One bell for the whole town | an event bus; an event that nobody wants is not an error |
| Who wants to hear what | rules with a pattern |
| Only from the third floor up | a pattern that looks inside the event |
| Just the address, please | changing the event before it is delivered |
| Somebody new in town | adding a listener without touching the sender |
| The town chronicle | an archive, and playing it again |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. It is also on the [website](https://jk-boot-up.github.io/aws/).

## What this version cannot show you

| On your computer | At AWS |
| --- | --- |
| A rule that is switched off still delivers. So the story does not show it. | A rule that is switched off is silent. |
| Every event is there at once, exactly once and in order. | It takes a moment, may come twice, and the order is not promised. |
| All the listeners are letterboxes (SQS), and they are always there. | A listener can also be a Lambda function, a workflow or a web address. If it does not answer, EventBridge [tries again](https://docs.aws.amazon.com/eventbridge/latest/userguide/eb-rule-retry-policy.html), on an ordinary bus for up to a day. After that the event is lost, unless you have named a queue for such cases. |
| The chronicle can be played as soon as the event has happened, and everybody hears it again. | An event can take [some minutes](https://docs.aws.amazon.com/eventbridge/latest/userguide/eb-archive.html) to reach the archive. A replay can be limited to certain rules. |
| Nobody checks who may ring the bell, or who may put something into a letterbox. | The bus and every letterbox have [notes](../../basics/iam/). A forgotten note for the letterbox is the most common reason why nothing arrives. |

## Good to know

An event says what has happened, in the past: "a fire has been reported". It does not say what somebody should do. Then a new listener can be added without asking anybody.

A pattern with a typing mistake is no error either. It simply never matches, and nobody hears anything. So test your patterns, as `listener` does here.

EventBridge is good for many kinds of events and many listeners. For a single waiting line, take SQS, and for very many events per second with a memory, take [Kafka](https://github.com/jk-boot-up/backend-infra/tree/main/messaging/kafka) or Kinesis. For "every morning at six", there is the EventBridge Scheduler. A clock like that never goes off in the stand-in.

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
