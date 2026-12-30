# Without servers

You bring the program, and Amazon looks after the computer under it.

- [Lambda](lambda/): Lambda runs your code only when something happens. In between, there is no computer waiting, and nothing to pay for it.
- [API Gateway](api-gateway/): API Gateway is one front door for many small programs: it finds the right one, checks who is coming, and keeps crowds away.
- [EventBridge](eventbridge/): EventBridge is a bell for events: one side says what has happened, and rules decide who hears about it.
- [Step Functions](step-functions/): Step Functions follows a plan with many steps, remembers which ones are done, and knows what to do when one goes wrong.
- [Kinesis](kinesis/): Kinesis is a set of moving belts for data: writers put things on them all day, and many readers can follow, each at their own pace.
