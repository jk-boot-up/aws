# RDS and Aurora

**RDS runs a normal database for you, with a second one that takes over, backups, and copies for reading. Aurora does the same with a storage of its own.**

**Without an AWS account:** works partly. The databases are real PostgreSQL servers, so nothing about them is pretended. But the part of Amazon, which looks after them, is played by a class in this project.

## The story

In the registry office of a small town stands one big book: who married whom. It must never be lost, not even in a fire. A second clerk in another house writes every line too. And for curious visitors, there is a copy in the reading room.

| In the story | What it shows |
| --- | --- |
| A book that somebody else looks after | a managed database |
| A second clerk writes along | Multi-AZ: a standby that is always complete |
| Fire in the office | failover, under the same address |
| A reading room | a read replica, which can be a little behind |
| A whole year crossed out | why a copy is not a backup, and restoring into a new database |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. It is also on the [website](https://jk-boot-up.github.io/aws/).

## What this version cannot show you

| On your computer | At AWS |
| --- | --- |
| The class [`Office`](src/main/java/com/jk/explore/aws/rds/Office.java) notices the fire, promotes the second clerk and moves the address. That takes a moment. | Amazon does it alone. It usually takes [one or two minutes](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/Concepts.MultiAZ.Failover.html), and in this time nobody can write. Then a new second clerk is hired. Here, nobody comes. |
| Both houses are containers on your computer. | They are in different [zones](../../basics/regions/), so a power cut hits only one of them. |
| The copyist has a cup of tea because the program says so. | The reading room is behind when there is a lot to copy, and nobody tells the reader. CloudWatch measures it. |
| The photograph is taken by the program, and only of one moment. | It is taken every day, and all lines in between are kept too. So you can go back to [almost every moment](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/USER_PIT.html) of up to 35 days. The result is a new database there as well. |
| Anybody in this network can open the book, without a password. That is fine for containers that live for a minute. | The database stands in a [private field](../../servers/vpc/), with its password in [Secrets Manager](../../security/secrets-manager/). |
| Nothing is updated, and nothing gets full. | Updates are put in at an hour of your choice, and the disk grows by itself if you allow it. |
| It costs nothing. | You pay for every hour in which it runs, for the disk and for the second clerk, see the [price list](https://aws.amazon.com/rds/pricing/). If you stop it, it [starts again by itself](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/USER_StopInstance.html) after seven days. |

## Good to know

Your program has to be ready for the fire. An open connection breaks, and the first try fails. Whoever tries again gets through, see `Trouble` for which errors that is true.

The second clerk of this kind (Multi-AZ instance) [does not answer questions](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/Concepts.MultiAZSingleStandby.html). For that you need the reading room, or the newer kind with two readable copies (Multi-AZ cluster).

**What is Aurora?** Amazon's own version of PostgreSQL and MySQL. The books are not copied from house to house. All of them use one storage, which lies in three zones. So the second clerk is ready faster, and the reading room is hardly behind. It can also shrink when nobody comes (Aurora Serverless). It is often more expensive for something small.

Many Lambda functions at the same time can use up all connections of a database. RDS Proxy stands in between and shares them, like [PgBouncer](https://github.com/jk-boot-up/backend-infra/tree/main/database-tools/pgbouncer). How PostgreSQL itself works is in [PostgreSQL](https://github.com/jk-boot-up/backend-infra/tree/main/databases/postgres), and the idea of copies in [Replication](https://github.com/jk-boot-up/backend-infra/tree/main/concepts/replication).

In this program, writing to the disk is not waited for (`fsync=off`), because the servers live for less than a minute. Never do that with a real book.

## Run

Docker must be running. The program starts up to three small PostgreSQL servers with 128 MB each. They can only be reached from this computer, and are removed at the end.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # the whole story, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
