# Secrets and keys

Keeping passwords, keys and logins safe.

- [KMS](kms/): KMS keeps master keys that nobody can take out. You bring what should be locked, or you get a small key and lock it yourself.
- [Secrets Manager and Parameter Store](secrets-manager/): Secrets Manager keeps passwords out of your code, and lets you change them without stopping anything. Parameter Store does the same for plain settings.
- [Cognito](cognito/): Cognito looks after the people who use your app: it signs them up, checks their password, and gives them a token that everybody else can check alone.
