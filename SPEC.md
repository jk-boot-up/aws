# Specification

The rules every project in this repository follows. Read this before adding or changing one.

## Who it is for

Somebody who knows nothing about the topic yet. They should understand it easily by watching, by listening, or by reading.

## How a topic is explained

- **One connected story.** Each project explains its topic as a whole, from the basics to the advanced parts. Each solution leads to the next problem.
- **A real-world example.** Every project has the everyday situation that suits its topic best: a zoo, a flower nursery, a night porter. Every project has its own story.
- **No numbered parts, anywhere.** Never "first demo, second demo, third demo", and no numbered acts, scenes, examples or lessons. This holds for videos, narration, pages, READMEs, code comments, program output and file names. A part is named after what happens in it.
- **Plain words.** Short sentences, and every new term explained when it first appears.
- **No version numbers in anything spoken.** Versions belong in the build files.
- **Honest.** Each README says what the service is not good at, and when to choose something else.

## No AWS account, and what that means

Nobody needs an AWS account for anything here. Everything runs on your own computer, against free stand-ins for Amazon's services, or against software that Amazon itself publishes for this purpose.

A stand-in is not the real thing. So every project says clearly what is missing:

- Near the top of the README, one line that begins with **Without an AWS account:** and says how well the topic works. The website shows it on the project's card.
- A section "What this version cannot show you" with a table: what happens on your computer, and what would happen at AWS. Every line is about this project, not about stand-ins in general.
- In the animation, a part "Only at the Real AWS" says the most important of it aloud.
- What the stand-in only pretends is never told as if it had happened. The program does not print a result that the stand-in made up. Where the program plays a part itself, such as a power failure, the README says so.
- What a stand-in really does is tried out first, and not taken from its documentation.
- Facts about the real AWS come from Amazon's documentation. Prices change, so they are described in words and linked, not written down.

`python3 tools/sitekit/site.py check` fails when a project does not have the line and the section.

## What a project contains

| Path | What it is |
| --- | --- |
| `README.md` | the idea in one sentence, the story, what each part shows, what is missing without an account, how to run and test it |
| `src/main/java` | the program that tells the story |
| `src/test/java` | tests of the parts, and one test of the whole story |
| `docs/expected-output.txt` | exactly what the program prints |
| `docs/animation.story` | the text of the animation |
| `docs/animation.html` | the narrated animation |
| `docs/audio/` | the narrator's voice, one file for each part |

A technology that is too heavy for the computer described below gets a page to read instead of a program, and the page says why.

## Code

- Java, built with Gradle through the wrapper, so nothing has to be installed first.
- Stable releases only, as close to the latest as possible. No previews or release candidates.
- Industry-standard practice: small classes with clear names, no deprecated calls, and compiler warnings about them fail the build.
- The output is the same on every run. Ports, random ids and times of day are never printed.
- `./gradlew test` is quick and needs no Docker. When a project needs a server, `./gradlew integrationTest` starts it in Docker and runs the whole story.
- Everything runs on your own computer. No AWS account, no real passwords or keys. Programs never read the AWS settings of the person who starts them, so they cannot reach a real account by accident.

## Memory

Everything must work on a computer with 8 GB of memory.

- Programs and tests have a heap of at most 128 MB, unless the technology cannot run with that.
- Every container has a firm memory limit, as low as the server allows.
- One project runs at a time.

## Animations

- Every project has one, with a narrator. The picture moves together with the words.
- **Sound on and off:** a button switches the narrator on or off at any moment, without losing the place.
- **Themes:** light, medium and dark, at least.
- Buttons to play, pause, replay a part and jump to any part. The keyboard works too.
- **One player bar, the same on all websites** (`https://jk-boot-up.github.io/player/player.js`), stays at the bottom: Back, Play, Next, a line to move along, the list of steps and the sound.
  Everything else is in its Settings. The page keeps its own buttons for when it is opened without the internet.
- The page shows the program's real output, and each part of the animation has the same name as the matching part of the output.
- The page opens straight from the disk and needs no internet connection.
- Without its sound files, the page still plays, silently.

How to build them: [`tools/README.md`](tools/README.md).

## Videos

Made later, and only when asked for.

## Layout

- A folder for each category, and in it a folder for each topic: `basics/iam`, `serverless/lambda`.
- The main `README.md` lists every topic. What is not there yet is marked "Planned".
- Topics that are already explained in [backend-infra](https://github.com/jk-boot-up/backend-infra), such as the first steps with S3, SQS and DynamoDB, are linked and not repeated.
- `LEARNING-PATH.md` says where to start and what to open next. Its sections have names, not numbers.

## What goes into git

- **Yes:** code, tests, documents, animation pages and their sound files.
- **No:** videos, build output, secrets.
- Commits and pushes happen only when the author asks. The author is the only name on a commit, and the message says what changed and nothing else.

## When a project is finished

- All its tests pass, and the output matches `docs/expected-output.txt` in repeated runs.
- The memory limits hold.
- The animation opens, plays, can be muted, and is readable in every theme. Each sound file is as long as its part of the picture.
- What the narrator says is what the code really does, and the limits without an account are written down and spoken.
- No numbered parts are left, and every link in the documents works.
- After a push, GitHub runs the quick tests of every changed project (`.github/workflows/tests.yml`). They have to be green.
- The project is listed in the main `README.md` and in the `README.md` of its category, and the website is rebuilt (`python3 tools/sitekit/site.py`).
