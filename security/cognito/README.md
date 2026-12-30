# Cognito

**Cognito looks after the people who use your app: it signs them up, checks their password, and gives them a token that everybody else can check alone.**

**Without an AWS account:** works partly. Signing up, logging in and the tokens are real. Letters, codes and the ready-made login page are missing.

## The story

A climbing hall has a reception that knows all members. Whoever has logged in there gets a wristband. The turnstiles in the hall do not have to ask the reception: they look at the stamp on the wristband, and at the time.

| In the story | What it shows |
| --- | --- |
| A new member | signing up, password rules, confirming an address |
| A wristband instead of a password | logging in, and what a token contains |
| The hall checks it alone | checking a token with the public key |
| Somebody helps with a pen | why a changed token is noticed |
| Only for trainers | groups, and why an old token does not know the new group |
| When the hour is over | expiry, and the refresh token |
| A lost wristband | what logging out can do, and what not |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. It is also on the [website](https://jk-boot-up.github.io/aws/).

## What this version cannot show you

| On your computer | At AWS |
| --- | --- |
| No letter is sent, and the stand-in accepts any code. So the story does not say that the code was checked. | A code comes by e-mail or as a message, and only the right one counts. For many e-mails, you connect your own sender. |
| You can guess passwords as often as you like. | After several wrong tries, the reception makes people wait longer and longer. |
| The reception stamps all tokens with a test key that comes with the stand-in. Everybody can have it, so never trust such a token. | The key is secret, every reception has its own, and it changes from time to time. So a turnstile has to look up the number of the key (`kid`), as `Turnstile` does. |
| Logging in happens with a user name and a password in the program itself. | There is a ready-made login page, passkeys, a second factor, and logging in with Google or with the company account. |
| The program is the app and the hall at the same time. | A web page and an app must not have a secret of their own. They use the login page, and the way that [OAuth](https://github.com/jk-boot-up/backend-infra/tree/main/security/oauth2) describes (with PKCE). |
| It costs nothing. | The [price](https://aws.amazon.com/cognito/pricing/) depends on how many different people log in during a month. |

## Good to know

A token can be read by everybody. The stamp only says that nobody has changed it. So do not put anything secret into it.

A wristband stays valid until its time is over, also after logging out. That is the price for turnstiles which do not have to ask. Whoever needs more, asks the reception (`receptionAccepts` in this program), or gives out wristbands that are only valid for some minutes. Amazon [describes this too](https://docs.aws.amazon.com/cognito/latest/developerguide/token-revocation.html).

There are three slips. The **access token** opens doors, and that is the one checked here. The **ID token** says who somebody is, and is for the app. The **refresh token** gets new ones, and must be kept well.

[`Turnstile`](src/main/java/com/jk/explore/aws/cognito/Turnstile.java) shows every step of the check. In a real program, take a library, or let the [API Gateway](../../serverless/api-gateway/) do it. Cognito is for the people who use your app. For programs and colleagues who work with AWS itself, there is [IAM](../../basics/iam/). Similar programs which you run yourself are [Keycloak](https://github.com/jk-boot-up/backend-infra/tree/main/security/keycloak) and others.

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
