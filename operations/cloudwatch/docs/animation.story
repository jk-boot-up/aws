title CloudWatch
sub An old wine cellar, two thermometers, and a bell that must not ring for nothing.
node red 0 0 🍷 Red wine
node white 0 2 🥂 White wine
node book 1 0 📈 Numbers
node diary 1 2 📓 Diary of the staff
node bell 2 0 🔔 Bell (alarm)
node owner 2 1 😴 Owner

# A Number Every Minute
In an old cellar lies wine. Red wine, and white wine. In each room there is a thermometer, and it reports every minute.
> red book : 12, 12, 13
> white book : 8, 8, 8
In the evening, somebody looks at the average. Red wine, thirteen and a half. That is fine.
= book : average: 13.5 : ok
Is it really? The highest number was twenty five. Somebody had left the door open.
= book : highest: 25 : bad
An average is polite. It hides the bad moments. So always look at the highest one as well.

# When Should the Bell Ring?
The owner sleeps upstairs. There is a bell, for emergencies. But when should it ring?
If it rings every time somebody opens the door, soon nobody will get up for it.
> red book : 25, for one minute : amber
So there is a rule. Too warm in two of the last three minutes.
= bell : 2 of 3 minutes
> book bell : only 1 of 3
= bell : silence : ok
> bell owner : sleep well : ok

# A Warm Night
Then comes a warm night. Fourteen degrees. Sixteen. Seventeen.
> red book : 14, 16, 17 : amber
Two of three are too high. That is not a door any more.
> book bell : 2 of 3 : bad
> bell owner : wake up! : bad
= owner : I am coming : ok
And this time, it is worth getting up.

# The Thermometer Says Nothing
Another night. The thermometer reports once, and then nothing more.
> red book : 12
x red book : no more reports : bad
Is that good? Nothing warm was reported. But perhaps the thermometer lies broken on the floor.
= bell : silence counts as bad : amber
> bell owner : please have a look : amber
You have to decide what silence means. In a cellar, it is bad news.

# The Diary of the Night
The numbers say that it is warm. But they do not say why. For that, there is a diary. Everybody writes into it.
> diary owner : counted the bottles
> diary owner : fed the cat
Nobody reads all of that in the middle of the night. The owner only looks for the word error.
> owner diary : only errors, please
> diary owner : a strange noise : bad
> diary owner : the machine has stopped : bad
There it is. The cooling machine.

# How Long Is It Kept
How long are the pages kept? If nobody says anything, for ever. And every page costs a little money.
= diary : kept for ever : bad
So one sentence belongs to every diary, on the very first day. After thirty days, throw it away.
= diary : 30 days : ok

# Only at the Real AWS ~
The numbers and the diary were really stored. But in the free stand-in, the bell never rings. So a small program of ours looked at the rule, and rang it.
= bell : rung by our program : amber
At the real Amazon, somebody looks at every rule, all the time. And the bell can do more than ring. It can send a message, or order more computers.
> bell owner : a message : ok
But the newest minute is often not complete there. So do not be too impatient.
= book : wait a minute : amber

# What to Remember ~
Numbers tell you that something is wrong. The diary tells you why.
= book : that : ok
= diary : why : ok
Let the bell ring only when somebody has to get up. And decide what silence means, before it is silent.
> bell owner : only if it matters : ok
