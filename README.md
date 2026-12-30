# aws

Learn AWS without an AWS account. Every topic is one real-world story with a small Java program that really runs on your own computer: no account, no credit card, no bill.

**Watch the stories in your browser: [jk-boot-up.github.io/aws](https://jk-boot-up.github.io/aws/)**

Not sure where to begin? Follow the [learning path](LEARNING-PATH.md).

## What you can learn without an account, and what not

The programs talk to free stand-ins for Amazon's services, or to software that Amazon itself publishes for this purpose. They use Amazon's own Java library, so the code is the same as for the real AWS. Only the address is different.

But a stand-in is not the real thing. It has no real distance, no real load, no real failures and no real bill, and some things it only pretends. **So every project has a section "What this version cannot show you"**, with what happens here and what would happen at AWS. The narrator says the most important of it too.

| | What it means here |
| --- | --- |
| works well | what you learn here is what happens at AWS, except for speed, limits and cost |
| works partly | the commands and the rules are right, but no real computer or network stands behind them |
| to read about, hardly to try out | the idea is explained, and you need a real account to see it work |

The programs never read the AWS settings of your computer, so they cannot touch a real account by accident.

## How the projects are made

All of them follow the same rules, written down in [SPEC.md](SPEC.md). Everything is made for a computer with 8 GB of memory. You need Java and Docker. Run one project at a time.

Each project has a narrated animation. The narrator can be switched on and off, and there are light, medium and dark colours.

## Already explained elsewhere

The first steps with these services are in the sister repository [backend-infra](https://github.com/jk-boot-up/backend-infra), also without an account:
[S3](https://github.com/jk-boot-up/backend-infra/tree/main/storage/s3), [DynamoDB](https://github.com/jk-boot-up/backend-infra/tree/main/databases/dynamodb), and [SQS and SNS](https://github.com/jk-boot-up/backend-infra/tree/main/messaging/sqs-sns).

## The basics

Folder: [`basics/`](basics/)

What everything else rests on.

| Topic | Without an account |
| --- | --- |
| [Regions and zones](basics/regions/) | works partly |
| [IAM](basics/iam/) | works well |
| [Private buckets](basics/private-buckets/) | works partly |

## Without servers

Folder: [`serverless/`](serverless/)

You bring the program, and Amazon looks after the computer under it.

| Topic | Without an account |
| --- | --- |
| [Lambda](serverless/lambda/) | works well |
| [API Gateway](serverless/api-gateway/) | works partly |
| [EventBridge](serverless/eventbridge/) | works well |
| [Step Functions](serverless/step-functions/) | works well |
| [Kinesis](serverless/kinesis/) | works partly |

## Secrets and keys

Folder: [`security/`](security/)

Keeping passwords, keys and logins safe.

| Topic | Without an account |
| --- | --- |
| [KMS](security/kms/) | works well |
| [Secrets Manager and Parameter Store](security/secrets-manager/) | works well |
| [Cognito](security/cognito/) | works partly |

## Networks and servers

Folder: [`servers/`](servers/)

Your own piece of the network, and the computers in it.

| Topic | Without an account |
| --- | --- |
| [VPC](servers/vpc/) | works partly |
| [EC2 and Auto Scaling](servers/ec2/) | works partly |
| [Load balancers](servers/load-balancers/) | works partly |
| [ECS and Fargate](servers/ecs/) | works partly |

## Databases

Folder: [`databases/`](databases/)

Databases that Amazon looks after.

| Topic | Without an account |
| --- | --- |
| [RDS and Aurora](databases/rds/) | works partly |
| [ElastiCache](databases/elasticache/) | works partly |
| [Which database for what](databases/choosing/) | a page to read |

## Running it safely

Folder: [`operations/`](operations/)

Seeing what happens, building it again from a file, and not being surprised by the bill.

| Topic | Without an account |
| --- | --- |
| [CloudFormation](operations/cloudformation/) | works well |
| [CloudWatch](operations/cloudwatch/) | works partly |
| [Costs and budgets](operations/costs/) | works partly |
| [CloudFront and Route 53](operations/cloudfront/) | to read about, hardly to try out |

## Everything together

Folder: [`together/`](together/)

One complete application, and how to get ready for a real account.

| Topic | Without an account |
| --- | --- |
| [A complete application](together/complete-application/) | works partly |
| [The first real account](together/first-real-account/) | a page to read |
