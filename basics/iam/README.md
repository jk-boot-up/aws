# IAM

**IAM decides who may do what in an AWS account. At first nobody may do anything, and every permission is written on a note.**

**Without an AWS account:** works very well. The stand-in really checks every request against the notes, and says no.

## The story

A zoo has many doors: to the feeding plans, to the medicine, and to the safe with the key of the lions' cage. Mia starts today as a keeper. She gets a key, but a key alone does not open anything.

| In the story | What it shows |
| --- | --- |
| A new keeper | a user with an access key, and no permission |
| A note that opens a door | a policy: which action, on which thing |
| One note for all keepers | groups |
| No means no | an explicit deny beats every allow |
| A coat for one afternoon | a role, and keys that expire |
| A lost key | replacing an access key |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. It is also on the [website](https://jk-boot-up.github.io/aws/).

## What this version cannot show you

| On your computer | At AWS |
| --- | --- |
| Notes with a condition, such as "only from this address" or "only with a second factor", are accepted, but the condition is ignored. | The condition decides. A note without a match opens nothing. |
| A typing mistake in a note, such as `s3:GetObjekt`, is accepted silently. | The console and the Access Analyzer warn you about it. |
| Roles, keys and notes work at once. | A change can need some seconds until every part of AWS knows it. |
| The keys of a role say when they expire. The story does not wait until then. | After that time they stop working, and a program has to fetch new ones. |
| The owner of the account has made-up keys, and is not checked while preparing things. | The owner is the root user. Protect that login with a second factor, and do not use it for daily work. |

## Good to know

Real people should not have a permanent access key at all. At AWS they log in through IAM Identity Center, and programs that run there get a role. A key that never expires sooner or later ends up in a file where it does not belong.

Begin with few permissions, and add what is missing. An asterisk is quickly written and hard to take back.

The program switches the checks of the stand-in on and off (`checkPermissions` in [`LocalCloud`](src/main/java/com/jk/explore/aws/iam/LocalCloud.java)). That exists only here: the real AWS always checks.

Who may use *your own* program is another question. For that, see [Keycloak](https://github.com/jk-boot-up/backend-infra/tree/main/security/keycloak).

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
