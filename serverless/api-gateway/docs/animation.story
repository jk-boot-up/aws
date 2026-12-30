title API Gateway
sub An old castle, one gate, and craftsmen who never stand at the road.
node ada 0 0 👩 Ada
node coach 0 2 🚌 A coach of guests
node gate 1 1 🏰 Gate (API Gateway)
node smith 2 0 ⚒️ Smith
node baker 2 1 🥖 Baker
node treasurer 2 2 👑 Treasurer
node potter 1 2 🏺 Potter

# One Gate for the Whole Castle
Behind the walls of an old castle, craftsmen are at work. But visitors know only one address. The gate.
Ada would like a horseshoe. The gatekeeper knows the way to the smith.
> ada gate : a horseshoe, please
> gate smith : for Ada
> smith gate : here it is
> gate ada : a horseshoe : ok
And for bread, he goes to the baker. Ada never has to know who lives where.
> ada gate : some bread
> gate baker : some bread
> baker ada : a warm loaf : ok

# Nobody of That Name
Then somebody asks for the dragon. There is no dragon in the plan.
> ada gate : the dragon, please
> gate ada : not found : bad
The smith and the baker did not even look up from their work.
= smith : not disturbed : ok
= baker : not disturbed : ok

# A Note for the Craftsman
What does the smith get to see? Not the visitor, but a small note. Which way they came, and what name was in the request.
> gate smith : horseshoe, name: Carl
= smith : reads the note : ok
The note always looks the same. So the smith can work without knowing anything about gates.

# Only with a Pass
In the treasure chamber lies the crown. For this door, the plan says, a pass is needed.
> ada gate : to the crown
> gate ada : who are you? : bad
Ada makes herself a hat out of paper, and tries again. Now the gatekeeper knows what she has. And it is not enough.
> ada gate : a paper hat?
> gate ada : no, you may not : bad
With the gold pass, she may go in.
> ada gate : the gold pass
> gate treasurer : let her see it
> treasurer ada : please do not touch : ok

# A Whole Coach Full of Guests
Then a coach arrives. All of them want bread, all at the same moment. But the bakery is small.
> coach gate : bread! bread! bread!
The gatekeeper has a bucket with three tokens. Everybody who goes in takes one.
> gate baker : three loaves
= gate : bucket empty : amber
> gate coach : too many, please wait : bad
Every second, one new token falls into the bucket. So a moment later, it works again.
= gate : a new token : ok
> gate baker : one more loaf : ok
The baker noticed only a little of the crowd.

# A Craftsman Has a Bad Day
And one day the kiln of the potter bursts.
> ada gate : a pot, please
> gate potter : a pot
> potter gate : the kiln in cellar 4! : bad
What does Ada hear? Only that something has gone wrong inside.
> gate ada : an error, sorry : bad
Where the kiln is, and what exactly happened, is nobody's business outside. It is in the castle's own book.
= gate : written in our own book : ok

# Only at the Real AWS ~
Here you have to know one thing. The free stand-in keeps the plan of a gate, but it lets nobody through. So our gatekeeper is a small program of our own.
= gate : played by our program : amber
The plan is real, and at Amazon it would be the same. But there, the limit for the crowd is only a target. Sometimes one more slips in.
= coach : about three, not exactly : amber
And every craftsman needs a note that allows the gate to wake him. If that is missing, visitors only see an error.
= smith : a note for the gate : amber

# What to Remember ~
One address outside, many small programs inside.
> ada gate : one address : ok
> gate smith : the right door : ok
Who may come in, and how many at once, is decided at the gate. So everybody behind it can do their work in peace.
= baker : works in peace : ok
