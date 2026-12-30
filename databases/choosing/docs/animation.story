title Which database for what
sub A family moves into an old house, and Grandma knows where everything belongs.
node grandma 0 1 👵 Grandma
node ledger 1 0 📒 Ledger (RDS)
node hooks 2 0 🗝️ Hooks (DynamoDB)
node fridge 1 1 🧲 Fridge (ElastiCache)
node attic 2 1 📷 Attic (S3)
node tree 1 2 🌳 Family tree (Neptune)
node diary 2 2 🌡️ Weather diary (Timestream)

# Boxes in the Hall ~
A family moves into an old house. In the hall stand boxes. Papers, keys, photographs, diaries.
Where does everything belong? The children say, big things here, small things there. Grandma shakes her head.
= grandma : how will you look for it?
That is the only question that counts. How will you look for it one day?

# Papers That Have to Add Up ~
First, the papers about money. If ten coins leave one purse, they have to arrive in another. Never only half of it.
> grandma ledger : 10 from here to there : ok
And nobody knows today what the family will want to know later. How much for food? How much in March?
> grandma ledger : and how much in March?
> ledger grandma : no problem : ok
For that, there are tables. At Amazon, this is called R D S, or Aurora. If you are not sure, begin with it.
= ledger : if in doubt, this one : ok

# A Hundred Keys ~
Then a box full of keys. For keys, there is always the same question. The key for the cellar, please.
> grandma hooks : the cellar, please
> hooks grandma : here : ok
Every key has a hook, and every hook has a name. It does not matter if there are a hundred or a hundred million. That is Dynamo D B.
= hooks : always equally fast : ok
But do not ask, which keys are older than ten years. For that, somebody would have to look at every hook.
> grandma hooks : all the old ones?
= hooks : look at every single one : bad

# The Note on the Fridge ~
What is for dinner today? Everybody asks that, ten times a day. So it stands on the fridge.
> grandma fridge : dinner: soup
> fridge grandma : soup : ok
If the note falls down, nobody is hurt. It is only a copy of what Grandma knows. That is ElastiCache.
= fridge : fast, may get lost : amber

# Photographs in the Attic ~
Ten thousand photographs. They are big, and once they are there, nobody changes them.
> grandma attic : 10,000 photographs : ok
They do not belong into the ledger. They would only make it heavy. They go to the attic, to S three. And in the ledger, there is only a note that says where.
> ledger attic : box 12, photo 7 : ok

# Special Boxes ~
Some things have a shape of their own. The diary of the weather has a value every minute, and is always read from this day to that day.
* diary
= diary : a value every minute : ok
And in the family tree, the lines are what matters. Who is the cousin of whose aunt?
* tree
= tree : the lines matter : ok
For such things, there are special databases. But only take one when you really need it. Every one of them wants to be looked after.
= grandma : only if it really hurts : amber

# Only at the Real AWS ~
There is no program for this story. It is for thinking. But almost every kind of box can be tried out on your own computer, and the page says where.
= grandma : try it out at home : ok
What you cannot see here is the bill. Some of these boxes cost nothing while nobody opens them. Others cost money at every hour, day and night.
= hooks : pay for each question : ok
= ledger : pay for each hour : amber

# What to Remember ~
Do not ask how big it is, or what is modern. Ask how you will look for it.
= grandma : how will you look for it? : ok
And if you do not know yet, put it into the ledger. You can always buy hooks later.
> grandma ledger : first of all, here : ok
