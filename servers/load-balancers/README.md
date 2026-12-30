# Load balancers

**A load balancer stands at the door and leads every visitor to a server that is free and well.**

**Without an AWS account:** works partly. The plan is kept by the stand-in, but it leads nobody anywhere. So a class in this project follows the plan, and sends real web requests to five small servers.

## The story

In a big barber shop, nobody walks to a chair alone. At the door stands a host. The host knows who is at work, who feels ill, and who is still on trial, and that children go upstairs.

| In the story | What it shows |
| --- | --- |
| One door, three chairs | taking turns |
| A barber feels ill | health checks, and why one bad answer is not enough |
| Children go upstairs | rules by path, in the order of their numbers |
| A new barber on trial | weights: a new version for a few visitors |
| The same chair as last time | sticky sessions with a cookie |
| Nobody leaves half shaved | taking a server out without cutting anybody off |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. It is also on the [website](https://jk-boot-up.github.io/aws/).

## What this version cannot show you

| On your computer | At AWS |
| --- | --- |
| The host is the class [`Host`](src/main/java/com/jk/explore/aws/loadbalancers/Host.java). It reads the rules, weights and limits which were written with Amazon's own library. | The host is a service with several computers of its own, in at least two zones. It gets bigger by itself when many people come. |
| The stand-in says that everybody is healthy, without asking anybody. The program does not use that answer. | The host asks by itself, every 30 seconds if you do not say anything else. |
| Exactly ten of a hundred customers go to the barber on trial. | About ten of a hundred. |
| The slip of paper contains the address of the barber. | It is encrypted, and it is only valid for a time that you choose. |
| The host waits for the last customer, however long it takes. | It waits [300 seconds](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/edit-target-group-attributes.html), if you do not say anything else, and then lets go. |
| Everything is on this computer and speaks plain `http`. | The host also takes care of the certificate for `https`. That alone is a good reason to have one. |

## Good to know

If all barbers seem ill, the host sends customers to [all of them](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/target-group-health-checks.html) again. Perhaps only the question is broken. `Host` does the same.

Ask a question that says something about this one server. If every barber answers "ill" as soon as the shared hot water is off, all of them are taken out at once.

The slip of paper is handy, but it hides a problem: if the barber goes home, everything he knew about you is lost. Better keep it where all of them can read it, for example in [ElastiCache](../../databases/elasticache/).

There are three kinds. The one shown here understands web requests (Application Load Balancer). The second passes on connections without looking inside, very fast (Network Load Balancer). The third is for firewalls. For small programs that mostly sleep, the [API Gateway](../../serverless/api-gateway/) can be cheaper. The idea without AWS is in [Load balancing](https://github.com/jk-boot-up/backend-infra/tree/main/concepts/load-balancing), [HAProxy](https://github.com/jk-boot-up/backend-infra/tree/main/api-gateways/haproxy) and [nginx](https://github.com/jk-boot-up/backend-infra/tree/main/api-gateways/nginx).

## Run

Docker must be running. The program starts [Moto](https://github.com/getmoto/moto), a free stand-in for AWS. It gets 300 MB at most, can only be reached from this computer, and is removed at the end. The host and the barbers are part of the program.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # the whole story, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
