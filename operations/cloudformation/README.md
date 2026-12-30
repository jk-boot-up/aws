# CloudFormation

**CloudFormation builds everything you need from one file, changes only what is different, and takes it all away again.**

**Without an AWS account:** works well for building, changing and taking away. What happens when something goes wrong in the middle cannot be seen.

## The story

A circus travels from town to town. In every town it is built in the same way: a ticket line, a list of the animals, an album for photographs. Nobody builds it from memory. There is a plan, and at the end nothing is left behind but the album.

| In the story | What it shows |
| --- | --- |
| One plan for every town | a template, parameters, and two stacks |
| Something is missing in the order | an order that is refused before anything is built |
| First look, then build | a change set |
| Only what is different | updating a stack |
| The circus moves on | deleting a stack, and keeping what is precious |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. It is also on the [website](https://jk-boot-up.github.io/aws/).

## What this version cannot show you

| On your computer | At AWS |
| --- | --- |
| If something goes wrong in the middle, the stand-in simply stops, and leaves half a circus standing. So the story does not show that. | Everything that was built is [taken down again](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/stack-failure-options.html) (rollback), unless you ask to keep it. |
| A kind of thing that does not exist is accepted without a word. | It is refused. |
| Limits for parameters, such as "at most 500", are not checked, and neither is the lock against deleting a whole stack. | Both work. |
| The list of changes does not say what has to be built anew. | It does, and that is the most important word in it. A thing that is [replaced](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/using-cfn-updating-stacks-update-behaviors.html) loses what was in it. |
| Nobody changes anything by hand. The stand-in could not find it. | You can ask what is different from the plan ([drift](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/using-cfn-stack-drift.html)). |
| Everything is there at once. | A queue takes seconds, and a database takes many minutes. |
| Nobody asks whether the builders may do that. | They need [permission](../../basics/iam/) for every single thing they build. |

## Good to know

The plan is in [`src/main/resources/circus.yaml`](src/main/resources/circus.yaml). The quick tests read it without building anything: does everything that is mentioned exist, and are the photographs really marked "keep"?

Mark whatever holds data with `DeletionPolicy: Retain`. Otherwise one order takes away the circus and the album too.

Once something has been built from a plan, change it only through the plan. Whoever moves a tent by hand will be surprised by the next change.

Many people do not write this file by hand. With the **CDK** you describe everything in Java, for example, and it makes the file for you. **SAM** is a short form for [Lambda](../../serverless/lambda/). [OpenTofu](https://github.com/jk-boot-up/backend-infra/tree/main/delivery/opentofu) does the same work for many clouds, and has to keep its own notes about what it has built.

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
