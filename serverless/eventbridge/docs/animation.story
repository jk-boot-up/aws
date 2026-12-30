title EventBridge
sub A small town, one bell, and listeners the bell ringer does not know.
node ringer 0 1 🔔 Bell ringer
node bus 1 1 🏛️ Town square (event bus)
node paper 2 0 📰 Newspaper
node brigade 2 1 🚒 Fire brigade
node florist 2 2 💐 Florist
node book 1 2 📖 Chronicle

# One Bell for the Whole Town
A small town has one bell. When there is a wedding, the bell ringer rings it.
> ringer bus : a wedding!
Who is listening? He does not know. Today, nobody is. And that is not a problem.
= bus : nobody wanted it
= ringer : I have done my part : ok
He does not wait for anybody, and nobody can hold him up.

# Who Wants to Hear What
Now the newspaper says: I want to hear everything. And the fire brigade says: only fires, please. These are rules, and the town square looks after them.
* paper brigade
> paper bus : everything, please
> brigade bus : only fires, please
Then there is a wedding, and a fire.
> ringer bus : a wedding!
> bus paper : a wedding : ok
> ringer bus : a fire!
> bus paper : a fire : ok
> bus brigade : a fire : ok
The newspaper has heard two things, and the fire brigade one.

# Only from the Third Floor Up
The long ladder is heavy. It is only needed when the fire is high up. So its rule looks more closely at the event. Third floor, or higher.
> brigade bus : ladder: floor 3 or more
> ringer bus : fire, first floor
= bus : no ladder needed
> ringer bus : fire, fifth floor
> bus brigade : the ladder! : ok
The bell ringer rings as always. He does not know anything about ladders.

# Just the Address, Please
The driver has no time to read a long report. The square makes it short for her. Street, and floor.
> ringer bus : a long report
= bus : makes it short : ok
> bus brigade : Tower Street 9, floor 5 : ok

# Somebody New in Town
A florist opens a shop, and would like to hear about weddings.
* florist
> florist bus : weddings, please
Does the bell ringer have to learn something new? No. Nothing changes for him at all.
> ringer bus : a wedding!
> bus florist : a wedding : ok
= ringer : nothing new for me : ok
But the florist has missed the wedding that was just before.
= florist : one missed : amber

# The Town Chronicle
Luckily, somebody has been writing everything down. The chronicle is read out once again.
* book
> book bus : what happened before
> bus florist : both weddings : ok
But careful. The newspaper is listening too, and hears everything again. If it does not notice, tomorrow the same wedding is in the paper twice.
> bus paper : again? : amber

# Only at the Real AWS ~
In our little town, everything arrives at once, in the right order, and only once. At the real Amazon, nobody promises that.
= bus : at once, in order: only here : amber
There, a listener can also be away. Then the bell is rung again and again, for some time.
= florist : away? try again : ok
And every letterbox needs a note that allows it to be filled. If nothing arrives, look there first.
= brigade : a note on the letterbox : amber

# What to Remember ~
Say what has happened, and not what anybody should do.
> ringer bus : there was a wedding : ok
The rules decide who hears it. So somebody new can come at any time, and the one who rings never has to know.
> bus paper : for you : ok
> bus florist : and for you : ok
