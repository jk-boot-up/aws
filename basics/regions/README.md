# Regions and zones

**AWS is not one big computer in the sky. It is many groups of buildings around the world, and you decide in which of them your things live.**

**Without an AWS account:** the rules can be tried out: what lives where, and what is separate. Real distance, and a building that really fails, cannot.

## The story

A flower nursery grows roses in Ireland. Its greenhouses stand in the same valley, but each has its own power and its own heating. Then a storm comes, and later the first customers from Japan.

| In the story | What it shows |
| --- | --- |
| Greenhouses in one valley | a region, and its Availability Zones |
| A storm | spreading servers over several zones |
| The next valley knows nothing | most things exist in one region only |
| One name in the whole world | bucket names are shared by everybody |
| A copy far away | copying to a second region |
| The way to the customer | distance costs time, and nobody can buy it back |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. It is also on the [website](https://jk-boot-up.github.io/aws/).

## What this version cannot show you

| On your computer | At AWS |
| --- | --- |
| The storm is played by this program: it switches off the servers of one zone itself. | A zone can really fail. AWS has a service for practising that, the Fault Injection Service. |
| The "servers" are entries in a list. No computer starts, and nothing grows on them. | They are real machines. They need a minute to start, and they cost money while they run. |
| Ireland and Tokyo are in the same small program, so both answer equally fast. The times in the story are calculated from the distance. | The answer really takes longer. Measured times are higher than the calculated ones, because cables take detours. |
| Copying to Tokyo is free and immediate. | Sending data from one region to another is slower, and it is charged. |
| Every region is open. | Some regions have to be switched on first, and not every service exists in every region. |

## Good to know

The bucket name in this story is a name in the shared namespace, where a name exists only once for all customers. By now one can also [reserve names for one's own account](https://docs.aws.amazon.com/AmazonS3/latest/userguide/gpbucketnamespaces.html), and Amazon recommends that for new buckets.

In older accounts, `eu-west-1a` may be another building than in the account of your friend. The [zone ID](https://docs.aws.amazon.com/global-infrastructure/latest/regions/aws-availability-zones.html), such as `euw1-az1`, means the same place for everybody.

Two zones are normal for anything important, and three are better. A second region is a big step: it costs more, and the data has to be kept in step. Take it for customers who are far away, for laws that say where data must stay, or when even the loss of a whole region must not stop you. How copies are kept in step is the story of [Replication](https://github.com/jk-boot-up/backend-infra/tree/main/concepts/replication).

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
