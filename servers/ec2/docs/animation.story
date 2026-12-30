title EC2 and Auto Scaling
sub A ski hire, two counters, and the first snow of the year.
node guests 0 1 ⛷️ Guests
node manager 1 0 🧑‍💼 Manager (Auto Scaling)
node sheet 1 2 📄 Sheet
node one 2 0 🏪 Counter
node two 2 1 🏪 Counter
node more 2 2 🏪 More counters

# A Counter by the Hour
A ski hire in the mountains needs a counter. You do not have to build it. You can rent one, and pay only while it is open.
> guests one : skis, please
There are small ones and big ones. Some have more room for memory, and some for thinking.
= one : small: 1 GB
= two : bigger: 8 GB
= more : for a lot of memory: 32 GB
Start small. You can always change it later.

# Closed for the Night
In the evening, the counter is closed. It costs almost nothing then. Only the cellar with the skis still has to be paid for.
= one : stopped : amber
In the morning it opens again. And while it was closed, somebody made it bigger. The number at the door is still the same.
= one : open, and bigger : ok
> guests one : skis, please
But if you give it back for good, it is gone. With everything that was in it.
- one

# One Sheet for All Counters
Soon there are several counters. They should all look the same. So everything is written on one sheet. What size, what is inside.
= sheet : size, contents
And a manager gets three numbers. At least two, at most six, and now two, please.
> sheet manager : like this
> manager one : open : ok
> manager two : open : ok
Not both on the same side of the valley. If there is a power cut, one of them stays open.

# A Counter Breaks Down
One night, the roof of a counter comes down.
! one
= one : closed : bad
Nobody has to be woken. The manager counts. Two are wanted, and one is there. So a new one is ordered, from the same sheet.
= manager : 2 wanted, 1 there : amber
> sheet manager : like this
> manager more : open : ok
= manager : 2 wanted, 2 there : ok
Whoever does it like that should never keep the only copy of anything in a counter.

# The First Snow
And then it snows. At eleven, a hundred and eighty guests are there. At noon, more than four hundred.
^ one
> guests one : skis!
+ guests two : skis!
The manager has one goal. About sixty guests for each counter. If there are twice as many, twice as many counters are needed.
= manager : goal: 60 each
> manager more : 4 more, quickly : ok
= more : 6 counters open : ok
In the afternoon it gets quiet. Now the manager closes them again, but slowly, one after the other. Perhaps another bus is on its way.
> manager more : close one
= more : 5, then 4, then 3
Open quickly, and close slowly. That is much better than the other way round.

# What the Day Costs
In the evening, they add it up. With the manager, it was thirty one hours, for all counters together.
= manager : 31 hours : ok
With six counters, open all day, it would have been forty eight.
= more : always 6: 48 hours : bad
And with only two? That would be cheap. But at noon, two hundred and forty guests would stand at each of them.
= two : 240 guests : bad

# Only at the Real AWS ~
Our counters are only lines on a list. Nobody can walk in, and no program runs there.
= one : only on a list : amber
The broken one was really replaced, by the stand-in itself. But it does not count guests. So during the snow, our own program was the manager.
= manager : played by our program : amber
At the real Amazon, it takes some minutes until the snow is noticed, and until a new counter is ready. So do not plan too tightly.
= more : ready in some minutes : amber

# What to Remember ~
Rent computers as you need them, and describe them on one sheet. Then any of them can be replaced.
> sheet manager : all the same : ok
And let somebody else count. Up quickly, down slowly, and never less than two.
> manager one : at least two : ok
> manager more : and more when it snows : ok
