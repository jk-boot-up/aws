# Learning path

Where to begin, and what to open next. Every link leads to a project with a story you can watch.

## The first evening

Three ideas on which everything else at AWS rests.

- [Regions and zones](basics/regions/): where your things live
- [IAM](basics/iam/): who may do what
- [Private buckets](basics/private-buckets/): keeping a vault closed

## A program without a server

From one small function to a whole plan. Nothing here runs while nobody needs it.

- [Lambda](serverless/lambda/): code that sleeps until something happens
- [EventBridge](serverless/eventbridge/): telling everybody who wants to know
- [Step Functions](serverless/step-functions/): many steps, and a plan B
- [API Gateway](serverless/api-gateway/): one door for many small programs
- [Kinesis](serverless/kinesis/): data that never stops coming

## Keeping secrets

Keys, passwords and the people who log in. Read [IAM](basics/iam/) first, because all of it rests on that.

- [KMS](security/kms/): a master key that nobody can take home
- [Secrets Manager and Parameter Store](security/secrets-manager/): passwords that change without anybody waiting outside
- [Cognito](security/cognito/): a wristband instead of a password

## Computers that run all day

First the network, then the computers in it, then the one who stands at the door.

- [VPC](servers/vpc/): your own piece of land
- [EC2 and Auto Scaling](servers/ec2/): computers by the hour, and more of them when it snows
- [Load balancers](servers/load-balancers/): one door, many chairs
- [ECS and Fargate](servers/ecs/): containers that are always there

## Where the data lives

Begin with the question which database fits, and then look at two that Amazon runs for you. S3 and DynamoDB are explained in the sister repository, and the main page links to them.

- [Which database for what](databases/choosing/): where everything belongs
- [RDS and Aurora](databases/rds/): one book, and a clerk who writes along
- [ElastiCache](databases/elasticache/): a fast board in front of a slow book
