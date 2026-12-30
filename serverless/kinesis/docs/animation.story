title Kinesis
sub A city marathon, chips in the shoes, and mats that never stop reporting.
node ana 0 0 🏃‍♀️ Ana
node ben 0 1 🏃 Ben
node star 0 2 🌟 Zola
node belt0 1 0 ➡️ Belt 0
node belt1 1 1 ➡️ Belt 1
node talk 2 0 🎙️ Commentator
node results 2 1 📋 Results team
node photo 2 2 📷 Photo team

# Every Time Goes onto a Belt
It is the morning of the city marathon. Every runner has a chip in the shoe. On the road, there are mats. Whoever runs over one is reported at once.
> ana belt1 : Ana, 10 km
+ ben belt0 : Ben, 10 km
The reports go onto belts that never stop. There are two of them, because one alone would be too slow.
= belt0 : Ben, Cleo, Eva, Finn
= belt1 : Ana, Dan
Who goes where? The name decides. And Ana always lands on the same belt.
> ana belt1 : Ana, 20 km : ok

# In the Right Order
Why is that so important? Because on one belt, everything stays in order. Ten, twenty, thirty kilometres.
> ana belt1 : 10 km
> ana belt1 : 20 km
> ana belt1 : 30 km : ok
= belt1 : Ana: 10, 20, 30 : ok
But was Ana on the mat before Ben? They are on different belts. From the belts alone, nobody can say.
= belt0 : Ben, 10 km
= belt1 : Ana, 10 km, before Ben? : amber
If you need to know that, the time itself must be in the report.

# Two Readers, One Race
The commentator reads all the reports aloud.
> belt0 talk : 12 reports
+ belt1 talk : 6 reports
= talk : 18 reports : ok
And the results team? It reads the same reports. Nothing has been taken away.
> belt0 results : 12 reports
+ belt1 results : 6 reports
= results : 18 reports : ok
Each of them goes at their own pace, and nobody is in anybody's way.

# A Coffee Break
The commentator reads five reports, and then needs a coffee. So a bookmark is put in.
> belt0 talk : 5 reports
= talk : bookmark at 5 : ok
Afterwards, the reading goes on exactly there. Seven are left.
> belt0 talk : the other 7 : ok
And without a bookmark? Then everything starts from the beginning. The results team is prepared for that. If the same time comes twice, it counts only once.
> belt0 results : 5, and then all 12 : amber
= results : 17 read, 12 count : ok

# A Star in the Race
Today, Zola is running too. The whole world is watching, and her shoe reports eighty times.
> star belt0 : Zola, Zola, Zola : amber
We put up more belts. Eight of them. Does it help? No. All of Zola's reports have the same name, so all of them go to the same belt.
> star belt0 : Zola, again and again : bad
= belt0 : full : bad
= belt1 : empty : amber
Eighty different runners, however, would keep all the belts busy. So it is not the number of belts that matters, but a good choice of names.

# The Race Once More
In the evening the photo team arrives. It has missed everything. But the reports are still on the belt.
> belt0 photo : from the beginning
+ belt1 photo : from the beginning
= photo : 18 reports : ok
How long do they stay there? One day, if you do not say anything else.
= belt0 : kept for 24 hours
= belt1 : kept for 24 hours

# Only at the Real AWS ~
Our belts take everything, however fast it comes. At the real Amazon, a belt has a limit. Whatever is too much is refused, and has to be sent once more.
= belt0 : no limit here : amber
There, belts can also be cut in two in the middle of the race. Our stand-in cannot do that properly, so we did not show it.
= belt1 : cutting: only at AWS : amber
And there, a report may arrive twice. Our results team would be ready for it.
= results : twice counts once : ok

# What to Remember ~
Put things on a belt when they never stop coming, and when several people want to read them.
> ana belt1 : 40 km : ok
> belt1 talk : at my own pace : ok
> belt1 results : at my own pace : ok
Choose the name so that order is kept where you need it, and so that the belts are used evenly. And keep your bookmark in a safe place.
= talk : bookmark : ok
