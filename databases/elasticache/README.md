# ElastiCache

**ElastiCache is a fast memory in front of a slow database: a question that has been asked before is answered from the board, and not from the book.**

**Without an AWS account:** works partly. The memory is real: two servers with Valkey, the program that ElastiCache runs as well. The part of Amazon, which looks after them, is played by a class in this project.

## The story

In a bird park, a hundred visitors a day ask the same thing: when are the penguins fed? The guide does not run to the office each time to open the big book. The answer stands on a board. But a board has less room, gets out of date, and can fall off the wall.

| In the story | What it shows |
| --- | --- |
| The same question all day | asking the cache first |
| An answer that gets old | a time limit for each note, and wiping it off |
| A second board at the back door | a primary for writing, a replica for reading |
| The board is full | what happens without a time limit, and with one |
| The board falls off the wall | failover, and what gets lost |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. It is also on the [website](https://jk-boot-up.github.io/aws/).

## What this version cannot show you

| On your computer | At AWS |
| --- | --- |
| The class [`Boards`](src/main/java/com/jk/explore/aws/elasticache/Boards.java) makes the board at the back the new one in front. | With "Multi-AZ" and automatic failover, [Amazon does it](https://docs.aws.amazon.com/AmazonElastiCache/latest/dg/AutoFailover.html), usually within seconds, and puts up a new second board. |
| The program changes the address itself. | There is one address for writing and one for reading. Both stay the same. |
| The connection between the boards is cut on purpose, so that one note is certainly missing. | The copy is a tiny bit behind all the time. So the last notes can be missing after every failure, but not always. |
| Each board has 48 MB, and is made even smaller for a while. | You choose the size, or take the serverless kind, which grows by itself. For very many notes, several boards share them (cluster mode). |
| There is no password and no encryption, because only this computer can reach the boards. | It stands in a [private field](../../servers/vpc/). Encryption and logins can be switched on. |
| It costs nothing. | You pay for every hour, also at night when nobody asks, see the [price list](https://aws.amazon.com/elasticache/pricing/). |

## Good to know

Whatever stands only on the board can be lost. The number of visitors today was only there, and one of them is missing now. Write such things into a database, or take MemoryDB, which does not lose anything.

Give every note an end. If you do not, and choose nothing else, the board does not accept anything new when it is full (`volatile-lru`: only notes with an end make room).

If the guide wipes a note off, somebody has to remember that. Every place in your program that changes the book has to know about the board. That is the hard part of a cache.

First measure, and only then put up a board. If the database is fast enough, you save yourself all this. For DynamoDB, there is a board of its own, DAX.

How to use the memory itself is in [Valkey](https://github.com/jk-boot-up/backend-infra/tree/main/caching/valkey) and [Redis](https://github.com/jk-boot-up/backend-infra/tree/main/caching/redis), and more ways to combine book and board in [Caching patterns](https://github.com/jk-boot-up/backend-infra/tree/main/concepts/caching-patterns).

## Run

Docker must be running. The program starts two small servers with [Valkey](https://valkey.io/), 48 MB each. They can only be reached from this computer, and are removed at the end.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # the whole story, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
