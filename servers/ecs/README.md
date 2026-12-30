# ECS and Fargate

**ECS keeps your containers running: you say how many you want, and it starts, replaces and renews them. With Fargate, you never see the computers under them.**

**Without an AWS account:** works partly. The plan is kept by the stand-in, but it starts nothing. So a class in this project follows the plan, and starts and stops real containers in Docker.

## The story

A small town in the mountains. As long as it snows, three snowploughs have to be on the road. The depot has a sheet that says what a plough is, and it keeps comparing: how many are wanted, and how many are out there?

| In the story | What it shows |
| --- | --- |
| One sheet for every plough | a task definition with its revisions |
| Three ploughs, always | a service with a desired count |
| One slides into the ditch | comparing and replacing |
| Better salt, without a break | a rolling deployment |
| Salt that ruins the engine | the circuit breaker, and going back by itself |
| The storm is over | stopping politely |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. It is also on the [website](https://jk-boot-up.github.io/aws/).

## What this version cannot show you

| On your computer | At AWS |
| --- | --- |
| The depot is the class [`Depot`](src/main/java/com/jk/explore/aws/ecs/Depot.java). It compares when the program asks it to. | ECS compares all the time. |
| The ploughs are containers in your own Docker, with 16 MB each. | With Fargate, each runs alone on a computer that you never see. You choose [from fixed sizes](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/fargate-tasks-services.html), and pay by the second. The stand-in also accepts sizes that do not exist. |
| A plough is ready when it says "on the road". | The load balancer asks each new container whether it is well, and only then does it count. |
| The depot sends out one new plough at a time, so there are never more than four. | Up to twice as many may be out at the same time, if you do not say anything else. Both limits [can be changed](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/deployment-type-ecs.html). |
| It gives up after three failures. | [At least three](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/deployment-circuit-breaker.html), and more for bigger services. You have to switch the circuit breaker on. |
| The image comes from the public Docker Hub, and what the ploughs say stays in Docker. | You usually keep your images in ECR. What the containers say goes to CloudWatch, and for both, the task needs a [role](../../basics/iam/). |

## Good to know

A container gets the signal SIGTERM and then has 30 seconds, if you do not say anything else, to finish its work. After that it is stopped hard. The ploughs here listen for it (`trap`). Many programs do not, because a shell is in front of them that keeps the signal to itself.

**Fargate or your own computers?** Fargate is simpler. Own [EC2](../ec2/) computers are cheaper if they are well filled all day, and you need them for special hardware.

**ECS or Kubernetes?** ECS is easier to learn, and exists only at AWS. [Kubernetes](https://github.com/jk-boot-up/backend-infra/tree/main/containers/kubernetes) can do more, runs everywhere, and is called EKS at AWS. The idea of comparing again and again is the same in both.

If a plough has nothing to do most of the day, [Lambda](../../serverless/lambda/) is cheaper.

## Run

Docker must be running. The program starts [Moto](https://github.com/getmoto/moto), a free stand-in for AWS, with 300 MB at most, and up to four tiny containers with 16 MB each. Everything is removed at the end.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # the whole story, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
