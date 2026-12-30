# The first real account

**What to do before you build anything in a real AWS account, so that nobody gets in, and no bill surprises you.**

**Without an AWS account:** a page to read. Nobody can show you an account without having one. You do not need one for anything else in this repository.

## The story

You have learned to drive in a big empty yard. Nothing could happen there. Now you have your licence, and stand at the side of a real road. Before you turn the key: put on the belt, look into the mirrors, and know where the brake is.

| In the story | At AWS | What to do |
| --- | --- | --- |
| The master key of the car | the root user: the address and password you signed up with | switch on a second factor (MFA), make no access keys for it, and put it away |
| A key for every day | a person in IAM Identity Center | work with this one, and give it a second factor too |
| The fuel gauge | AWS Budgets | a small limit, and an e-mail when half of it is gone, and when it is expected to be reached |
| One road at a time | a region | choose one near you, and always look at the top of the page which one is open |
| Around the block, not across the mountains | one small thing | build it with [CloudFormation](../../operations/cloudformation/), look at it, and take it away again |
| The engine off, the lights off | tidying up | delete the stack, and look for [what is left](../../operations/costs/) the next day |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. It is also on the [website](https://jk-boot-up.github.io/aws/).

## What this version cannot show you

| Here | At AWS |
| --- | --- |
| Nobody asks for your name, telephone number or card. | All of them are needed when you sign up. Do that yourself, at [aws.amazon.com](https://aws.amazon.com/), and never through a link in an e-mail. |
| Nothing costs anything, ever. | With the [Free plan](https://docs.aws.amazon.com/awsaccountbilling/latest/aboutv2/free-tier-plans.html) you get credits, and are not charged. It ends after six months, or when the credits are used up. With the Paid plan, everything above the credits costs money. |
| A mistake is gone when the program ends. | What you build stays until you take it away. |
| The programs in this repository only talk to your own computer. | They would build real things if you gave them a real address and real keys. Do not do that without reading them. |

## Before the first drive

These steps take about an hour, and are worth it.

1. Choose the **Free plan** if you want to learn. Not every service is part of it. When it ends, the account is closed, and what is in it is kept for 90 days, in case you want to go on with the Paid plan. Conditions change, so read [the page about it](https://docs.aws.amazon.com/awsaccountbilling/latest/aboutv2/free-tier-plans.html) on the day you sign up.
2. Take a long password that you use nowhere else, and switch on [MFA for the root user](https://docs.aws.amazon.com/IAM/latest/UserGuide/root-user-best-practices.html). Whoever has this key has everything.
3. Make a person for every day in [IAM Identity Center](https://docs.aws.amazon.com/singlesignon/latest/userguide/what-is.html). One warning: setting it up for a whole organization (AWS Organizations) moves you from the Free plan to the Paid plan. Read what the page tells you before you click.
4. Set a [budget](https://docs.aws.amazon.com/cost-management/latest/userguide/budgets-create.html). It only calls, and switches nothing off, see [Costs and budgets](../../operations/costs/).
5. Never write a key into a program, and never push one to GitHub. Strangers search there all day, and find it within minutes. For your own computer, `aws login` or Identity Center give you keys that expire.

## The first drive

A good first trip is a [private bucket](../../basics/private-buckets/) or a small [function](../../serverless/lambda/). Both cost next to nothing.

Leave these for later, because they cost money at every hour, even when nobody uses them: [load balancers](../../servers/load-balancers/), NAT gateways, [databases](../../databases/rds/), [ElastiCache](../../databases/elasticache/), and addresses.

## When something goes wrong

- **A key was seen by others:** switch it off first, then make a new one, and only then look for what happened.
- **A bill that you do not understand:** look at it by service and by region in Cost Explorer, switch off what you find, and write to AWS Support. Questions about bills are free.
- **You have had enough:** delete everything first, and then [close the account](https://docs.aws.amazon.com/accounts/latest/reference/manage-acct-closing.html).
