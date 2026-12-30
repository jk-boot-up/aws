# CloudFront and Route 53

**CloudFront keeps copies of your pages close to your readers, all over the world. Route 53 tells them where to go.**

**Without an AWS account:** hardly to try out. There is only one computer here, and no world. The plan of the signs and the tickets for subscribers are real, and two small classes in this project play the rest.

## The story

A newspaper is printed in one place, and read in Tokyo and in Lima. Nobody flies to the printing house for a page. There is a kiosk in every city that keeps the page for a while. And at the crossroads stands a sign that says where the paper is made today.

| In the story | What it shows |
| --- | --- |
| A kiosk in every city | edge locations: the first reader waits, the others do not |
| Yesterday's paper | how long a copy is kept |
| A mistake on the front page | throwing copies away, and why new names are better |
| Only for subscribers | signed addresses |
| Where is the paper today? | DNS, health checks and failover |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. It is also on the [website](https://jk-boot-up.github.io/aws/).

## What this version cannot show you

| On your computer | At AWS |
| --- | --- |
| The kiosks are two objects of the class [`Kiosk`](src/main/java/com/jk/explore/aws/cloudfront/Kiosk.java), and both are here. You cannot see that they are fast. | There are hundreds of places all over the world. The way to the next one is short, and that is the whole point. |
| A day passes because the program moves its clock. | A copy is kept for [24 hours](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/Expiration.html), if you do not say anything else. A page can say so itself (`Cache-Control`). If hardly anybody asks for it, it can be thrown away earlier. |
| Throwing away works at once. | It takes a moment until all kiosks have done it. The first [1,000 a month](https://aws.amazon.com/cloudfront/pricing/) are free. |
| The tickets are made by Amazon's own library. Our kiosk checks them itself. | CloudFront checks them. There are also tickets for many pages at once (signed cookies). |
| The class [`SignPost`](src/main/java/com/jk/explore/aws/cloudfront/SignPost.java) answers, because nobody can ask the stand-in for the way. The program says that the house is ill. | Route 53 answers questions from all over the world, and asks the houses itself. It can also share people out by weight, or [send them to the nearest house](https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/routing-policy.html). |
| The name `paper.example` exists only here. | A name has to be bought, and costs something every year. A certificate for it is free. |
| Nobody attacks the paper. | CloudFront keeps off big floods of requests, and can be combined with a filter (WAF). |

## Good to know

Whatever changes gets a new name: `style-7.css` instead of `style.css`. Then nobody has to throw anything away, and even the copy in the reader's own browser is right. [Amazon says the same](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/Invalidation.html).

Never let a kiosk keep a page that was made for one person. If the name of a customer is on it, the next customer sees it too. Say `Cache-Control: private, no-store` for such pages.

If your files are in S3, keep the [bucket private](../../basics/private-buckets/), and let only CloudFront in (origin access control).

A sign is remembered for as long as it says (TTL). So make this time short *before* you move, and not on the day itself.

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
