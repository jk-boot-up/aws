title Step Functions
sub A family moves house, with a plan on the door.
node plan 1 1 📋 Plan (Step Functions)
node rooms 0 0 📦 Rooms
node crane 2 0 🏗️ Crane
node lift 0 2 🛗 Lift
node stairs 1 2 🪜 Stairs
node neighbour 2 2 👵 Mrs Green

# A Plan on the Door
A family moves house. So much to do! So they hang a plan on the door. First pack, then carry, then sign.
= plan : pack, carry, sign
Somebody looks after the plan, and ticks off what is done.
> plan rooms : pack!
> rooms plan : done : ok
= plan : packed, now carry : ok
If somebody asks in the middle of it how far they are, the plan knows.

# All Rooms at the Same Time
A small flat has only a kitchen. But this house has a kitchen, an attic and a cellar. For each room, the plan says the same thing, and all three are packed at the same time.
> plan rooms : pack the kitchen
+ plan rooms : pack the attic
+ plan rooms : pack the cellar
> rooms plan : 3 boxes on the list : ok
Only when all of them are ready does it go on.

# A Piano, or Not
Is there a piano? In the small flat there is none, so the plan simply goes on.
= plan : piano? no : ok
In the big house there is one. Then a crane is needed.
= plan : piano? yes : amber
> plan crane : please come
> crane plan : the piano is out : ok
The same plan fits both.

# The Lift Is Broken
Now all the boxes go into the lift. But the lift does not move.
x plan lift : go down : bad
What do people do then? They press the button again. And once more.
x plan lift : go down! : bad
x plan lift : please! : bad
= lift : broken : bad
After three tries, it is enough. The plan has a second way. Take the stairs.
> plan stairs : then like this : ok
= stairs : slow, but it works : ok
Nobody had to call the family for that. It was in the plan.

# Waiting for a Signature
At the end, the new neighbour has to sign for the parking space. The plan sends her a slip of paper.
> plan neighbour : please sign
And now? She is having coffee. The plan waits. Nobody stands at the door. No computer is running.
= plan : waiting : amber
Then she signs, and sends the slip back. The plan knows exactly which move it belongs to, and goes on.
> neighbour plan : signed, Mrs Green : ok
= plan : finished : ok

# The Diary of the Move
In the evening, they look at the diary. Every step is there, in the right order. Also that the lift was broken, and that they took the stairs.
= plan : every step written down : ok
= lift : broken, 3 tries
= stairs : used instead : ok
If something goes wrong one day, you do not have to guess where.

# Only at the Real AWS ~
The plan was really followed here. But our neighbour is a small program, and she signs at once. At the real Amazon, a plan can wait for a year.
= neighbour : only a program : amber
Our lift is always broken in the same way. Real things break only sometimes, and always differently.
= lift : always broken : amber
And there, every step from one box to the next costs a tiny bit of money. Waiting is free.
= plan : steps cost, waiting does not : amber

# What to Remember ~
When something has many steps, write them into a plan, and let somebody else look after it.
= plan : I remember everything : ok
Try again when something is only stuck. Have a second way when it is really broken. And waiting for people is no problem at all.
> plan stairs : a second way : ok
> neighbour plan : when I am ready : ok
