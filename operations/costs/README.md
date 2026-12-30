# Costs and budgets

**At AWS you pay for what exists, and not only for what you use. So find what was forgotten, put names on everything, and set a limit that calls you.**

**Without an AWS account:** works partly. Searching for forgotten things works as it does at AWS. But nothing costs anything here, so the spending is made up, and a class in this project looks ahead.

## The story

A holiday house belongs to a whole family. In summer, everybody switches something on. In autumn they all leave, and in the cellar two freezers are still running. The bill comes at the end of the month, and nobody knows whose freezers they are.

| In the story | What it shows |
| --- | --- |
| The family has left | forgotten disks and addresses |
| Whose is this? | tags |
| A small lamp, all month long | why hours matter more than the price for one hour |
| A limit that calls you | a budget, with what is spent and what is expected |
| Lights off | a last picture, and then away with it |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. It is also on the [website](https://jk-boot-up.github.io/aws/).

## What this version cannot show you

| On your computer | At AWS |
| --- | --- |
| Nothing costs anything. The six that are spent on the tenth day are made up. | The bill grows every hour. Cost Explorer shows for what. |
| The class [`Forecast`](src/main/java/com/jk/explore/aws/costs/Forecast.java) goes on in a straight line, and the telephone is a line of text. | AWS Budgets also looks at earlier months, and sends an e-mail. |
| The answer comes at once. | The numbers are brought up to date [a few times a day](https://docs.aws.amazon.com/cost-management/latest/userguide/budgets-managing-costs.html). So a call can come many hours too late. |
| There are no prices in this project. They change, and they are different in every region. | They are in the [calculator](https://calculator.aws/), and in the price list of each service. |
| Only disks and addresses are searched for, in one region. | Look into every [region](../../basics/regions/). Other favourites: load balancers without anybody behind them, [hatches](../../servers/vpc/) (NAT gateways), old snapshots, stopped [databases](../../databases/rds/) that start again, and [diaries](../cloudwatch/) that are kept for ever. |

## Good to know

**A budget is not a brake.** It calls you, and everything goes on. You can add an action that forbids new things, but you have to set it up yourself.

If you have a new account, set a budget on the first day, before you build anything. The page about [the first real account](../../together/first-real-account/) says how.

Put the name of the owner on everything when it is made. The simplest way is in the [plan](../cloudformation/). For the bill, you have to switch on which names it should show, and that only works from that day on.

Saving is mostly not a trick: switch off what nobody needs, take the smaller size, and throw old things away. Only after that is it worth promising to stay for a year or more (Savings Plans).

Moving data costs too, out into the internet, and even from one zone to another.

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
