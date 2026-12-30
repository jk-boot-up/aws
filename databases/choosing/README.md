# Which database for what

**AWS has more than a dozen databases. The question is not which one is best, but how you will ask for your things later.**

**Without an AWS account:** a page to read. There is no program for this topic, but almost every kind of database can be tried out on your computer, and the table says where.

## The story

A family moves into an old house, with boxes full of things: papers about money, a hundred keys, photographs, a diary of the weather, a family tree. Where does everything belong? Grandma does not ask how big a thing is. She asks: how will you look for it one day?

| What it is | At AWS | Try it on your computer |
| --- | --- | --- |
| The papers about money: everything has to add up | **RDS** or **Aurora** | [RDS](../rds/), [PostgreSQL](https://github.com/jk-boot-up/backend-infra/tree/main/databases/postgres) |
| A hundred keys on hooks: always asked for by name, and very fast | **DynamoDB** | [DynamoDB](https://github.com/jk-boot-up/backend-infra/tree/main/databases/dynamodb) |
| The note on the fridge: needed all the time, no harm if it is lost | **ElastiCache** | [ElastiCache](../elasticache/) |
| Photographs in the attic: big, many, and hardly ever changed | **S3**, which is not a database at all | [S3](https://github.com/jk-boot-up/backend-infra/tree/main/storage/s3) |
| Folders, and each looks different | **DocumentDB** (speaks like MongoDB), or DynamoDB | [MongoDB](https://github.com/jk-boot-up/backend-infra/tree/main/databases/mongodb) |
| The diary of the weather: a value every minute | **Timestream for InfluxDB** | [InfluxDB](https://github.com/jk-boot-up/backend-infra/tree/main/databases/influxdb) |
| The family tree: who is related to whom | **Neptune** | [Neo4j](https://github.com/jk-boot-up/backend-infra/tree/main/databases/neo4j) |
| Cooking recipes: find everything with apples | **OpenSearch Service** | [OpenSearch](https://github.com/jk-boot-up/backend-infra/tree/main/search/opensearch) |
| How much did we spend on heating in ten years? | **Redshift**, or **Athena** for files in S3 | [ClickHouse](https://github.com/jk-boot-up/backend-infra/tree/main/databases/clickhouse), a similar one |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. It is also on the [website](https://jk-boot-up.github.io/aws/).

## What this version cannot show you

| Here | At AWS |
| --- | --- |
| You read which service fits. | You would try it out with your own data, and measure. That is the only way to be sure. |
| The programs behind the links are the open ones that many of these services are built on, or similar ones. | The services add backups, copies and updates. Some of them do not know every command of the original. |
| Prices are not compared. | They are very different: some cost nothing while nobody asks, and others cost money at every hour. The [AWS calculator](https://calculator.aws/) helps. |

## Three questions that decide most of it

- **How will you ask?** Always by one name: DynamoDB. In ways that you do not know yet: a database with tables, such as RDS.
- **Does everything have to be right at the same moment?** Money that leaves one account has to arrive in another. Databases with tables are best at that.
- **How evenly is it used?** If nobody comes at night, take something that costs nothing then. If it is busy all day, a server of its own is cheaper.

## Good to know

If you do not know, begin with PostgreSQL (RDS or Aurora). It can do a lot: tables, folders of different kinds, searching, and even finding similar things. Many programs never need anything else.

Take a second kind of database only when something really hurts. Each one has to be learned, backed up and paid for.

Do not choose a database for its size. Almost nobody has too much data for PostgreSQL. Choose it for the way you ask.

Amazon has a [guide of its own](https://docs.aws.amazon.com/decision-guides/latest/databases-on-aws-how-to-choose/databases-on-aws-how-to-choose.html), which is longer and names all of them.
