title IAM
sub A zoo with many doors, and a new keeper with a key that opens nothing.
node mia 0 0 🧑‍🌾 Mia
node ben 0 1 👨‍🌾 Ben
node olga 0 2 👩‍💼 Olga
node door 1 1 🚪 Doors (IAM)
node plans 2 0 📋 Feeding plans
node medicine 2 1 💊 Medicine
node safe 2 2 🗝️ Safe

# A New Keeper
Mia starts today at the zoo. She gets a key with her name on it. Happily, she goes to the feeding plans.
> mia door : Mia, the lions' plan, please
> door mia : not allowed : bad
The door knows who she is. But nobody has written down that she may come in. At the beginning, nobody may do anything.
= door : I know her, but : amber

# A Note That Opens a Door
So she gets a note. May read, all feeding plans. Such a note is called a policy.
= door : Mia: may read plans : ok
> mia door : the lions' plan?
> door plans : let her in : ok
> plans mia : the lions' plan : ok
The medicine stays closed. And she may only read the plan, and not change it.
x mia medicine : medicine? : bad
x mia plans : cake for the lions! : bad

# One Note for All Keepers
Then Ben comes, and then many others. Must everybody get a note? No. There is a group, the keepers, and the group has the note.
= door : keepers: may read plans : ok
> ben door : I am a keeper
> door plans : let him in : ok
> plans ben : the lions' plan : ok
When somebody leaves the group, all of that is gone at once.

# No Means No
Olga is the boss. Her note says: may do everything.
> olga door : the medicine?
> door medicine : let her in : ok
But there is a second note. Nobody goes to the safe alone, not even Olga.
= door : Olga: never the safe : amber
x olga safe : the lions' key? : bad
Everything is allowed, and one thing is forbidden. Which one counts? The no. Always.
= olga : no means no : amber

# A Coat for One Afternoon
Today, the vet is ill. Mia knows how to help. Does she get the note for the medicine for ever? No. She puts on the vet's coat.
> mia door : may I wear the coat?
> door mia : for 15 minutes : ok
> mia medicine : the medicine : ok
In the coat, she is the vet, and not a keeper. So the feeding plans are closed now.
x mia plans : the lions' plan? : bad
The coat is called a role. After a while, it stops working by itself. And in the book, you can still read that it was Mia.
= door : the vet, worn by Mia : ok

# A Lost Key
On the way home, Mia loses her key. She says so at once. The old key is cancelled, and she gets a new one.
> mia door : I lost my key!
> door mia : a new one : ok
Somebody finds the old one, and tries it.
x olga door : the old key? : bad
= door : nobody knows this key : ok
The notes stay the same. Only the key is new.
> mia plans : with the new key : ok

# Only at the Real AWS ~
Here, every door was really checked. But some things are missing.
= door : really checked : ok
A note can also say: only from the office, or only with a second factor. Our stand-in ignores such conditions. The real Amazon does not.
= mia : only from the office? : amber
And at the real Amazon, a new note can need a few seconds until every door knows it.
= plans : knows it later : amber

# What to Remember ~
At first, everything is closed. A note opens exactly one thing.
> mia door : only what I need : ok
A no is stronger than every yes. And for special work, take a coat that expires, and not a key for ever.
= door : no beats yes : ok
= mia : a coat, not a key : ok
