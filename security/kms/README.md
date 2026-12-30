# KMS

**KMS keeps master keys that nobody can take out. You bring what should be locked, or you get a small key and lock it yourself.**

**Without an AWS account:** works well. The stand-in really locks and unlocks, and really refuses. But its keys lie in the memory of an ordinary program, and not in a safe.

## The story

A small perfumery lives from its secret formulas. The master key lies in the vault of a bank, and not even the owner may take it home. Notes are locked at the counter. For a thick book, the bank gives out a small key.

| In the story | What it shows |
| --- | --- |
| A key that never leaves the bank | encrypting and decrypting with a KMS key |
| A book is too big for the counter | a data key, also called envelope encryption |
| A label that must be right | the encryption context, and noticing changes |
| The apprentice | permission to lock, but not to open |
| A new lock, and the old boxes | rotating a key |
| Closed, but not thrown away | switching a key off, and the waiting time before it is deleted |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. It is also on the [website](https://jk-boot-up.github.io/aws/).

## What this version cannot show you

| On your computer | At AWS |
| --- | --- |
| The master key is in the memory of the stand-in. Somebody who looks into the container can find it. | The keys are in special machines (HSM) which never give them out, not even to the people at Amazon. |
| While the key is waiting to be deleted, the stand-in still opens boxes with it. So the story does not show that. | A key that is waiting for deletion [cannot be used](https://docs.aws.amazon.com/kms/latest/developerguide/deleting-keys.html). After 7 to 30 days it is gone, and so is everything that was locked with it. |
| The stand-in accepts a waiting time of three days. | Less than seven days is refused. |
| Only the note of the apprentice is checked. | Every key also has a list of its own (the key policy). If that list does not mention somebody, and does not hand the decision over to IAM, no [note](../../basics/iam/) helps. |
| The key is renewed because the program asks for it. | It can be renewed [by itself](https://docs.aws.amazon.com/kms/latest/developerguide/rotate-keys.html), every year if you do not say anything else. |
| Nobody writes down who opened what. | Every use of the key is written down in CloudTrail. |
| It costs nothing. | A key of your own costs a little every month, and every request too, see the [price list](https://aws.amazon.com/kms/pricing/). |

## Good to know

Most of the time you never call KMS yourself. You tell S3, a database or a queue which key to use, and they do what the perfumery does with its book: a small key for the data, and the small key locked with the master key.

Never keep the open small key. The class [`Chest`](src/main/java/com/jk/explore/aws/kms/Chest.java) uses it and forgets it. In a real program, take Amazon's Encryption SDK for this, instead of writing it yourself.

The label (encryption context) is not secret, and it is written into the log. Do not put names or numbers of customers into it.

KMS is for keys. A password that your program needs in readable form belongs into [Secrets Manager](../secrets-manager/), which uses KMS itself. The same ideas without AWS are in [Vault](https://github.com/jk-boot-up/backend-infra/tree/main/security/vault).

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
