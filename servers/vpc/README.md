# VPC

**A VPC is your own piece of the network at AWS: you divide it into fields, put up signposts, and decide who may walk where.**

**Without an AWS account:** works partly. Fields, signposts and rules are kept by the stand-in, but no data ever moves. A class in this project reads the rules and says who could reach whom.

## The story

A campsite lies between a road and a wood. On the meadow by the road stands the kiosk, where everybody may come. The kitchen is in the wood, and no stranger should get there. Signposts, a gate, a hatch and a fence make sure of that.

| In the story | What it shows |
| --- | --- |
| A piece of land of your own | a VPC, subnets, and five addresses that are missing |
| The road to the outside | an internet gateway and a route table: what makes a subnet public |
| A hatch that only opens outwards | a NAT gateway for private subnets |
| Who may knock at which tent | security groups, also with another group instead of an address |
| A fence round the whole wood | a network ACL, its order, and the forgotten way back |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. It is also on the [website](https://jk-boot-up.github.io/aws/).

## What this version cannot show you

| On your computer | At AWS |
| --- | --- |
| No data is sent. The class [`Guide`](src/main/java/com/jk/explore/aws/vpc/Guide.java) reads the signposts and rules, and works out the answer. | The network itself follows the rules. The [Reachability Analyzer](https://docs.aws.amazon.com/vpc/latest/reachability/what-is-reachability-analyzer.html) can tell you why something does not arrive. |
| `Guide` knows only what the story needs: addresses of the old kind (IPv4), ports, and one direction for tents. | There is more: IPv6, rules for going out, lists of addresses, and connections to other networks. |
| Both fields are in some zone, and no zone ever fails. | Every field lies in exactly one [zone](../../basics/regions/). So you build each of them at least twice. |
| The hatch is there at once, and costs nothing. | It takes some minutes to build. It costs money for every hour and for everything that passes through, see the [price list](https://aws.amazon.com/vpc/pricing/). Public addresses cost something too. |
| The five missing addresses are counted correctly. | They are [the same five](https://docs.aws.amazon.com/vpc/latest/userguide/subnet-sizing.html): for the network, the router, the name service, one for later, and the last one. |

## Good to know

A field is "public" only because of its signpost. There is no switch for it. If the way to everywhere (`0.0.0.0/0`) leads to the gate, it is public, and if it leads to the hatch, it is private. A computer in a public field also needs a public address.

Use security groups for almost everything. They remember who has asked, so the answer always gets back. A network ACL [does not remember anything](https://docs.aws.amazon.com/vpc/latest/userguide/infrastructure-security.html), and is only needed for rough rules, such as "this address, never".

Name another group in a rule, and not an address, as the kitchen does with the kiosk. Then it does not matter how many kiosks there are, and where.

If the kitchen only needs S3 or DynamoDB, it needs no hatch. There is a direct path for both (a gateway endpoint), and it is free.

Every account starts with a VPC in each region, whose fields are all public. It is good for a first try, and not for a kitchen.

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
