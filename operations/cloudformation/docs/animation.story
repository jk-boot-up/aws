title CloudFormation
sub A travelling circus that is built in every town from the same plan.
node boss 0 1 🎩 Director
node plan 1 0 📐 Plan (template)
node builders 1 1 👷 Builders (CloudFormation)
node river 2 0 🎪 Circus in Riverton
node hill 2 2 🎪 Circus in Hillford
node album 1 2 📔 Album

# One Plan for Every Town
A circus travels from town to town. A line for the tickets, a list of the animals, an album for photographs. Every time the same.
Nobody builds it from memory. There is a plan.
> boss builders : Riverton, please
> plan builders : how it is done
> builders river : line, list, album : ok
> boss builders : and Hillford
> builders hill : line, list, album : ok
Two towns, one plan. Only the name is different. And nobody has forgotten a rope.

# Something Is Missing in the Order
Somebody sends an order, and forgets to say where.
> boss builders : build it!
> builders boss : in which town? : bad
Nothing was built. The builders read the whole order, before they pick up a hammer.
= builders : read first : ok

# First Look, Then Build
The director wants a loudspeaker in Riverton, and tickets that are held for longer. So there is a new plan.
= plan : new: loudspeaker : ok
But before anybody starts, the director asks, what would you do?
> boss builders : what would change?
> builders boss : a new loudspeaker
> builders boss : the ticket line: a little
Nothing has happened yet. That is just a list. Read it slowly. If it says that something precious is taken away, this is the moment to say stop.
= river : as before : ok

# Only What Is Different
The list is good. So, please, go ahead.
> boss builders : yes, do it
> builders river : a loudspeaker : ok
> builders river : tickets: 90 seconds : ok
The tent stayed where it was. The animals did not notice anything. Only what was different in the plan has been changed.
And Hillford? Nobody has asked for anything there.
= hill : 30 seconds, as before

# The Circus Moves On
In Hillford, the last show is over. One order is enough.
> boss builders : take Hillford away
> builders hill : take it all down
- hill
The ticket line is gone, and the list too. No forgotten tent peg that costs money for years.
Only the album is still there. In the plan it says, keep this.
* album
= album : the elephant is still here : ok
Write that next to everything you cannot buy again.

# Only at the Real AWS ~
Our builders really build. But they are not careful. If something goes wrong in the middle, they simply stop, and half a circus is left standing.
= builders : here: stop halfway : bad
At the real Amazon, they take everything down again. As if nothing had happened.
= river : there: all or nothing : ok
And there, the list of changes also says what has to be built anew. Look for that word, before you say yes. Whatever is built anew is empty.
= plan : anew? then it is empty : amber

# What to Remember ~
Write a plan, and keep it where you keep your code.
> plan builders : how it is done : ok
First ask what would change, and then say yes. And mark what has to stay when everything else goes.
> builders boss : what would change : ok
= album : keep this : ok
