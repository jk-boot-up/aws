title Lambda
sub A small hotel at night, and a porter who sleeps until somebody rings.
node ada 0 0 👩 Ada
node carl 0 1 👨 Carl
node other 0 2 👧 Other guests
node bell 1 1 🛎️ Bell (Lambda)
node porter 2 0 🧥 Porter
node second 2 2 🧥 Second porter

# A Bell at Night
It is three in the morning, in a small hotel. Nobody sits at the desk. Why should they? Hardly anybody comes.
= bell : nobody here
Ada rings the bell. Now a porter gets up, comes, and gives her the key.
> ada bell : the key, please
> bell porter : wake up!
> porter ada : good evening, here is the key : ok
That is Lambda. Your code sleeps until something happens. You never see the computer it runs on.

# The Porter Stays Awake for a While
But Ada had to wait a little, because the porter first had to get dressed. This is called a cold start.
> bell porter : wake up!
= porter : getting dressed : amber
Carl rings just after her. The porter is still awake, and comes at once.
> carl bell : a towel, please
> bell porter : a towel
> porter carl : here you are : ok
He even remembers that Ada was there.
= porter : 2 guests so far : ok

# Two Bells at the Same Time
Now two guests ring at the same moment. One porter can only help one guest. So a second porter comes.
> other bell : a pillow, please
* second
> bell second : wake up!
= second : getting dressed : amber
> second other : here is the pillow : ok
But the second one has never heard of Ada.
= porter : 2 guests so far
= second : 1 guest so far : amber
So never keep anything important in the head of a porter. Write it into a book that all of them can read.

# A Wish That Cannot Be Granted
Emil wants the moon. That does not work, and he is told so.
> other bell : the moon, please
> bell porter : the moon?
> porter other : we do not have the moon : bad
It harms nobody else. The next guest gets her key, as always.
> ada bell : the key, please
> porter ada : here is the key : ok

# A Story That Takes Too Long
And then Gus wants to hear a story. A very, very long one. But the house has a rule. After ten seconds, it is over.
> other bell : a long story
> bell porter : a long story
= porter : once upon a time : amber
x porter other : and then : bad
The porter is sent away in the middle of a sentence. The next one has to get dressed again, and has forgotten everything.
= porter : getting dressed again : amber
= bell : 10 seconds, no more
So give every function a sensible limit, and be ready for it.

# What the Night Costs
What does it cost? You pay for the time in which somebody really works, and for how much memory he needs. Three hundred guests, a fifth of a second each. That is thirty units.
= bell : 300 guests: 30 : ok
A porter who sits there all night would be fourteen thousand and four hundred.
= porter : sitting all night: 14400 : bad
But careful. If the bell rings all the time, the one who sits there is cheaper.
= bell : always ringing? count again : amber

# Only at the Real AWS ~
The porter here is real. This is Amazon's own runtime. But the hotel around him is missing.
= porter : Amazon's own runtime : ok
We woke the second porter ourselves. At Amazon, he comes by himself, and so do a hundred more.
= second : woken by our program : amber
Here, getting dressed counts as working time. At Amazon, it has its own limit. And there, every porter has a note that says what he may do.
= bell : no notes, no bill here : amber

# What to Remember ~
A function sleeps, wakes up, helps, and forgets.
> bell porter : wake up! : ok
= porter : and forget again : ok
It is wonderful for things that happen now and then. For work that never stops, take something else.
= bell : now and then : ok
