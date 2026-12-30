title Cognito
sub A climbing hall, a reception, and wristbands that need no questions.
node mia 0 1 🧗‍♀️ Mia
node forger 0 2 🖊️ Somebody with a pen
node reception 1 0 🛎️ Reception (Cognito)
node band 1 1 🎟️ Wristband
node gate 2 1 🚧 Turnstile
node store 2 2 🚪 Store room

# A New Member
Mia wants to climb. At the reception, she signs up. As her password, she would like the word rope.
> mia reception : I am Mia, password: rope
> reception mia : too easy to guess : bad
So she thinks of something longer. That is accepted. But does the address she gave really belong to her?
> mia reception : a long password
> reception mia : first confirm your address : amber
She gets a code, brings it back, and now she is a member.
> mia reception : here is the code
> reception mia : welcome : ok

# A Wristband Instead of a Password
Does she have to say her password at every door now? No. She says it once, at the reception.
> mia reception : my password
And gets a wristband. On it are her name, and how long it is valid. One hour.
> reception band : Mia, for one hour
> band mia : put it on : ok
Everybody can read what is on it. But the password is not on it.
= band : no password on it : ok

# The Hall Checks It Alone
At the turnstile, nobody phones the reception. There is a stamp on the wristband. The turnstile knows what the stamp of the reception looks like. But it cannot make such a stamp itself.
> mia gate : my wristband
= gate : stamp? time? fine! : ok
> gate mia : come in : ok
So a thousand people can go through, and the reception does not notice anything.
= reception : not asked at all : ok

# Somebody Helps with a Pen
Then somebody finds a wristband, and writes another name on it. Max.
> forger band : Mia becomes Max : bad
It looks almost right. But the stamp was made for exactly the words that were there before.
> forger gate : I am Max
> gate forger : forged : bad
Even one changed letter would have been enough.

# Only for Trainers
There is also a store room, only for trainers. Mia is not one yet.
> mia store : may I?
> store mia : only for trainers : bad
A week later, she becomes a trainer. The reception writes it down. She goes to the store room again. And still, it does not open.
> reception mia : you are a trainer now : ok
> mia store : may I now?
> store mia : not on your wristband : bad
Of course. The old wristband knows nothing about it. With a new one, it works.
> reception band : Mia, trainer
> mia store : may I now?
> store mia : come in : ok

# When the Hour Is Over
After an hour, the wristband is no longer valid.
> mia gate : my wristband
> gate mia : the time is over : bad
Does she have to type her password again? No. She got a second slip, for renewing.
> mia reception : please renew it
> reception band : another hour : ok

# A Lost Wristband
And if the wristband is lost? Mia reports it. The reception does not accept it any more.
> mia reception : I have lost it!
= reception : not valid here any more : ok
But the turnstile asks nobody. It sees a real stamp, and a time that is not over yet.
> band gate : a real stamp
= gate : come in : amber
That is the price for being so fast. So wristbands should not be valid for long.

# Only at the Real AWS ~
Our stand-in sends no letters, and it accepts every code. At the real Amazon, only the right code counts.
= reception : any code works here : amber
It also uses a stamp that everybody can download. That is fine for practising, and for nothing else.
= band : a stamp for practice : bad
And there, you get a finished login page, with a second factor, or with an account that people already have.
= mia : a login page, a second factor : ok

# What to Remember ~
Say your password in one place only. Everywhere else, the wristband is enough.
> reception band : one hour : ok
> band gate : checked without asking : ok
Everybody can read it, nobody can change it, and it is valid until its time is over. So keep that time short.
= gate : a short time is safer : ok
