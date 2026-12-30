# EC2 and Auto Scaling

**EC2 rents out computers by the second. Auto Scaling watches a group of them: it replaces broken ones, and orders more when it gets crowded.**

**Without an AWS account:** works partly. The computers exist only on a list, so nothing runs on them. But the group really replaces a computer that has disappeared. When it gets crowded, this program decides.

## The story

A ski hire in the mountains has a few counters. On most days, two are enough. Then the first snow falls, and everybody wants skis at the same time. Nobody can build a counter that fast, but they can be rented by the hour.

| In the story | What it shows |
| --- | --- |
| A counter by the hour | instances, and types for different work |
| Closed for the night | stopping, starting, changing the size, giving back |
| One sheet for all counters | a launch template and an Auto Scaling group |
| A counter breaks down | the group replaces it |
| The first snow | target tracking, up fast and down slowly |
| What the day costs | paying for what is open |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. It is also on the [website](https://jk-boot-up.github.io/aws/).

## What this version cannot show you

| On your computer | At AWS |
| --- | --- |
| A computer is a line on a list. You cannot log in, and the program at its start (`user data`) never runs. | It is a real computer. It takes about a minute until it is ready, and only then does your program start. |
| The stand-in lets you change the size of a running computer, and accepts sizes that do not exist. | It has to be stopped for that. And not every size is free in every zone at every moment. |
| The class [`Thermostat`](src/main/java/com/jk/explore/aws/ec2/Thermostat.java) decides how many counters are open, because the stand-in never measures anything. | You only write down the goal, and [target tracking](https://docs.aws.amazon.com/autoscaling/ec2/userguide/as-scaling-target-tracking.html) does the rest. It looks at the measured values, so it takes some minutes to notice the snow. |
| A counter counts as soon as it is ordered. | A new computer needs time to warm up. The group waits for that before it orders even more. |
| The guests are a row of numbers in the program. | Real guests come through a [load balancer](../load-balancers/), which shares them out and asks whether everybody is well. |
| You can ask for nine counters, although six are allowed, and get them. So the class makes sure of the limit itself. | More than the largest number is refused. |
| Hours are only counted. | You pay [by the second](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-instance-lifecycle.html), at least a minute each time. While it is stopped, you still pay for the disk. The [price list](https://aws.amazon.com/ec2/pricing/) shows how much cheaper it gets if you promise to stay, or accept that it can be taken away (Spot). |

## Good to know

The names of the types can be read: in `r7g.xlarge`, `r` means a lot of memory, `7` is the generation, `g` stands for Amazon's own processors, and `xlarge` is the size. Start with a small one of the kind `t` or `m`, measure, and then change it.

Never keep anything important on such a computer. The group throws it away without asking. Pictures belong in S3, and data in a [database](../../databases/).

Up fast and down slowly: too many counters for an hour cost a little, and too few cost guests.

You have to look after these computers yourself, with updates and all. If you do not want that, use [Lambda](../../serverless/lambda/) for short work, and [containers](../ecs/) for everything that runs all day.

## Run

Docker must be running. The program starts [Moto](https://github.com/getmoto/moto), a free stand-in for AWS. It gets 400 MB at most, can only be reached from this computer, and is removed at the end.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # the whole story, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
