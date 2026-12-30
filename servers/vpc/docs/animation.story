title VPC
sub A campsite between a road and a wood, and signs that say who may go where.
node road 0 0 🥾 A hiker on the road
node gate 1 0 ⛩️ Gate
node kiosk 2 0 🍦 Kiosk on the meadow
node loud 0 2 📻 A loud neighbour
node hatch 1 1 🪟 Hatch
node kitchen 2 2 🍲 Kitchen in the wood

# A Piece of Land of Your Own
You rent a piece of land, for a campsite. By the road there is a meadow, and behind it a wood. Everybody who camps there gets a number.
= kiosk : meadow: 10.0.1
= kitchen : wood: 10.0.2
On the meadow, there should be room for two hundred and fifty six. But only two hundred and fifty one are free. Five numbers are always kept by Amazon.
= kiosk : 251 pitches : amber
And no field may lie across another one. Whoever tries that is told that the land is taken.
= kitchen : no overlap : ok

# The Road to the Outside
A hiker comes along the road, and would like to get to the kiosk. But there is no way in.
x road kiosk : no way : bad
So we build a gate. And still, nobody comes. Why? The signpost is missing.
* gate
x road kiosk : still no way : bad
Only when a sign says, everything outside through the gate, does it work.
= gate : signpost: outside : ok
> road gate : to the kiosk
> gate kiosk : welcome : ok
And exactly this sign makes the meadow a public field. In the wood, there is no such sign. But from the kiosk to the kitchen, there is always a path across the campsite.
> kiosk kitchen : across the campsite : ok

# A Hatch That Only Opens Outwards
The kitchen needs bread from outside. But no stranger should come to the kitchen. What now?
There is a hatch. From inside, you can call out and get an answer.
> kitchen hatch : bread, please
> hatch road : bread, please
> road hatch : here you are
> hatch kitchen : bread : ok
From outside, it cannot be opened.
x road kitchen : hello? : bad
= kitchen : no way in : ok

# Who May Knock at Which Tent
Every tent has its own little rules. The kiosk says, everybody may come to my counter.
> road kiosk : at the counter : ok
But not to the back door. Nobody has allowed that, so it is forbidden.
x road kiosk : at the back door : bad
The kitchen says, only the kiosk may come to me. It does not name a number, but the kiosk itself.
> kiosk kitchen : two soups : ok
x loud kitchen : soup for me? : bad
If tomorrow there are three kiosks, nothing has to be changed.

# A Fence round the Whole Wood
One neighbour is very loud. So there is a fence round the whole wood, with a list. The lowest number is read first. Ninety, not him. A hundred, everybody else.
x loud kitchen : number 90: no : bad
> kiosk kitchen : number 100: yes
But then the kiosk waits for its soup, and nothing comes. The fence has no memory. It does not know that somebody has asked.
x kitchen kiosk : the soup : bad
The way back has to be allowed as well.
= kitchen : way out: allowed : ok
> kitchen kiosk : the soup : ok
The rules of a tent are cleverer. They remember who has asked. So most of the time, you do not need the fence at all.

# Only at the Real AWS ~
Here, not a single hiker has really walked. The free stand-in only keeps the map and the rules. Our program reads them, and works out who would get where.
= road : only worked out : amber
At the real Amazon, the network follows the rules by itself. There, the hatch also costs money, every hour, and for everything that goes through.
= hatch : costs money there : amber
And there, every field lies in one zone. So build everything twice, in case one of them has a power cut.
= kitchen : build it twice : amber

# What to Remember ~
A signpost to the gate makes a field public. A signpost to the hatch keeps it private.
> gate kiosk : public : ok
> kitchen hatch : private : ok
Put on the meadow only what strangers have to reach. And the kitchen belongs in the wood.
= kitchen : in the wood : ok
