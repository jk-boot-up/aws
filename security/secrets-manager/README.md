# Secrets Manager and Parameter Store

**Secrets Manager keeps passwords out of your code, and lets you change them without stopping anything. Parameter Store does the same for plain settings.**

**Without an AWS account:** works well. Labels, versions, throwing away and getting back are real. The clock that changes a password by itself is missing.

## The story

Behind a bookshop there is a small jazz club, and at its door you have to say a password. It changes often. Nobody may be locked out because of that, neither the guests who are a little late, nor Tom, who carries messages in and out all evening.

| In the story | What it shows |
| --- | --- |
| Not written on the door | a program asks for the secret by its name |
| A new password, without closing the club | rotation in four steps |
| The guest who is a little late | the old version stays valid for a while |
| Tom has a good memory | remembering a secret, and the danger in it |
| The board in the hall | Parameter Store: settings in folders, with their history |
| Thrown away by mistake | a recovery window |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. It is also on the [website](https://jk-boot-up.github.io/aws/).

## What this version cannot show you

| On your computer | At AWS |
| --- | --- |
| The program changes the password itself, whenever the story needs it. | You say how often, and Secrets Manager calls a [Lambda function with these four steps](https://docs.aws.amazon.com/secretsmanager/latest/userguide/rotate-secrets_lambda-functions.html). For databases at AWS, it can do it alone. |
| The door is a class that knows two passwords. | A database usually has only one password for each user. Then two users take turns, or programs try again after a refusal. |
| The secrets are not locked in the stand-in. Somebody who looks into the container can read them. | They are locked with a key from [KMS](../kms/). |
| Everybody may read everything. | Reading needs [permission](../../basics/iam/), for each secret, and every reading is written down in CloudTrail. |
| A parameter can be locked too (`SecureString`), but the stand-in shows it openly, even if you do not ask for that. So the story leaves it out. | It stays locked, unless you ask for the open form and may use the key. |
| An hour passes because the program moves its clock. | Your program waits a real hour. Amazon has libraries that remember secrets for you. |
| Asking costs nothing. | Every secret costs a little each month, and every question too, see the [price list](https://aws.amazon.com/secrets-manager/pricing/). Plain parameters are free. |

## Good to know

**Secrets Manager or Parameter Store?** If something has to change regularly, or a database is behind it, take Secrets Manager. For settings, and for a few secrets that hardly ever change, Parameter Store is enough. A plain parameter can hold [4 KB](https://docs.aws.amazon.com/systems-manager/latest/userguide/parameter-store-advanced-parameters.html).

Tom's memory is needed, because asking every time is slow and costs money. But then a program can hold an old password. If it is refused, the program should ask the safe once more, and not wait for the hour to end. That is an improvement you can build into [`Doorman`](src/main/java/com/jk/explore/aws/secrets/Doorman.java).

The passwords here are made up and appear in the output, so that you can follow the story. A real program never prints a secret, and never writes one into a log.

Best of all is a secret that does not exist. Between services at AWS, use roles instead of passwords, see [IAM](../../basics/iam/). The same topic without AWS is [Vault](https://github.com/jk-boot-up/backend-infra/tree/main/security/vault).

## Run

Docker must be running. The program starts [Moto](https://github.com/getmoto/moto), a free stand-in for AWS. It gets 200 MB at most, can only be reached from this computer, and is removed at the end.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # the whole story, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
