title A complete application
sub A photo contest for cats, where nobody has to wait at the door.
node ada 0 0 👧 Ada
node photos 1 0 🖼️ Photos (S3)
node box 2 0 📬 Letterbox (SQS)
node desk 2 1 🛎️ Reception (Lambda)
node list 1 1 📒 List of cats (DynamoDB)
node bell 1 2 🔔 Bell (EventBridge)
node jury 0 2 🧑‍⚖️ Jury
node hard 2 2 📦 Difficult cases

# One Plan for Everything
A photo contest for cats. There is a place for the photos, a letterbox, a list, and a bell for the jury.
* photos box
* list bell jury hard
All of it stands in one plan, and was built with one order. Nobody has clicked anything together by hand.
= list : still empty
= box : no letters

# A Cat Arrives
Ada sends a picture of her cat. She puts it down, and goes away. She does not have to wait for anybody.
> ada photos : my cat Minka : ok
The picture brings its own letter.
> photos box : a new picture
And the letter wakes the reception. Until now, it was asleep, and cost nothing.
> box desk : a letter for you
> photos desk : let me see
> desk list : Minka, from Ada : ok
Then the reception rings the bell. Whoever wants to know hears it. Today, that is the jury.
> desk bell : a new cat!
> bell jury : a new cat: Minka : ok

# Many at Once
In the evening, everybody comes at the same time. Three pictures in one minute.
> ada photos : Tiger
+ ada photos : Snow
+ ada photos : Pepper
> photos box : three letters
= box : 3 letters : amber
Does anybody have to stand in a line? No. The letters wait, and the people go home.
> box desk : one after the other
> desk list : Tiger, Snow, Pepper : ok
= box : empty : ok
= list : 4 cats : ok

# The Same Letter Twice
Now and then, the post brings the same letter twice. That is part of the deal. Rather twice than never.
> box desk : Pepper, once more : amber
The reception looks into the list. Pepper is already there. So there is nothing to do.
> desk list : Pepper?
> list desk : I know that cat : ok
= list : still 4 cats : ok
And the bell stays silent. The jury should not think that there are two Peppers.
= bell : silence : ok

# That Is Not a Cat
Emil has made a mistake. He has sent his shopping list. Two loaves of bread.
> photos box : a new picture
> box desk : a letter for you
= desk : that is not a cat! : bad
The letter goes back, and comes again. And once more. After three tries, it is put aside.
> box hard : after 3 tries : amber
= hard : 1 letter : amber
Somebody can look at it tomorrow. The others do not have to wait for that. Mia, the next cat, is already in the list.
> desk list : Mia : ok

# No More Than Necessary
What may the reception do? It may look at pictures.
> desk photos : show me Mia
> photos desk : here : ok
And may it throw one away? No. It never needs to do that. So it is not allowed to.
> desk photos : throw it away
> photos desk : no : bad
If somebody ever steals its key, not much can happen.

# The List for the Jury
In the end, five cats are in the list. Mia, Minka, Pepper, Snow and Tiger.
> list jury : 5 cats : ok
Nobody has sat at the door. And if nobody sends a picture tomorrow, almost nothing costs money.
= desk : asleep again : ok

# Only at the Real AWS ~
The reception is real. It runs in the same box that Amazon uses. But who takes the letters to it? Here, that is a small program of ours.
> box desk : carried by us : amber
At the real Amazon, this happens by itself. And when a thousand letters come, more and more receptions wake up. Here, there is only one.
= desk : there: as many as needed : ok
And we have no real roles. The reception carries a key. At Amazon, it would not need one.
= photos : there: a role, no key : amber

# What to Remember ~
Let everybody go home at once, and do the work afterwards.
> photos box : a letter : ok
> box desk : when there is time : ok
Expect that a letter comes twice. Put aside what does not work. And give nobody more than they need.
= list : twice is fine : ok
= hard : for tomorrow : ok
