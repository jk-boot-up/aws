title Regions and Zones
sub A flower nursery in Ireland, a storm, and customers in Japan.
node house1 0 0 🏡 Greenhouse A
node house2 0 1 🏡 Greenhouse B
node house3 0 2 🏡 Greenhouse C
node office 1 1 🌹 Nursery in Ireland
node tokyo 2 0 🗼 Tokyo
node customer 2 2 🧑‍🌾 Customer in Japan

# Greenhouses in One Valley
Amazon has groups of buildings all over the world. One such group is called a region. Think of it as a valley.
= office : one valley, one region
In the valley there are several greenhouses. They are close together, but each has its own power and its own heating. These are the zones.
= house1 : own power : ok
= house2 : own power : ok
= house3 : own power : ok

# A Storm
The gardener has six tables with roses, and puts two of them into each greenhouse. The six tables with tulips all go into the first one. That is so convenient.
> office house1 : roses, and all the tulips
> office house2 : roses
> office house3 : roses
In the night a storm comes, and in the first greenhouse the power fails.
! house1
= house2 : roses are fine : ok
= house3 : roses are fine : ok
Four of six rose tables are left. Of the tulips, none.
= office : roses 4 of 6, tulips 0 : bad
So spread what is important over several zones.

# The Next Valley Knows Nothing
There is also a valley in Tokyo. The gardener puts up a box for orders in Ireland.
^ house1
= office : 1 box for orders : ok
And in Tokyo? There is no box. The valleys do not tell each other anything.
= tokyo : no box : amber
If something seems to have disappeared at Amazon, you are often just looking in the wrong region.

# One Name in the Whole World
But there is an exception. The seed store gets a name. And in this kind of register, a name exists only once, for all customers in the whole world.
= office : little nursery seeds : ok
x tokyo office : the same name? : bad
= tokyo : refused : bad
So choose a name that nobody else would think of.

# A Copy Far Away
The nursery has the seeds of a very old rose. The gardener sends a copy to Tokyo.
> office tokyo : seeds of the old rose : ok
Then the seeds in Ireland are lost.
= office : lost : bad
But in Tokyo, they are still there.
= tokyo : the old rose : ok
> tokyo office : here you are : ok
Nobody makes such a copy for you. You have to ask for it.

# The Way to the Customer
Now a customer in Japan opens the web page of the nursery. The question travels to Ireland, and the answer travels back.
> customer office : do you have roses?
> office customer : yes : amber
Even light needs almost a tenth of a second for that. If the page asks twenty times, one after the other, that is two seconds.
= customer : 2 seconds of waiting : bad
From Tokyo, it would be there at once.
> tokyo customer : yes : ok

# Only at the Real AWS ~
What is not real here? The storm was played by our own program. And the servers are only entries in a list.
= house1 : a played storm : amber
Both valleys are inside one small computer, so the long way was calculated, and not measured.
= tokyo : not really far away : amber
At the real Amazon, copies to another region also cost money. And not every region offers everything.
= office : copies cost money : amber

# What to Remember ~
A region is a valley. A zone is a greenhouse in it, with its own power.
= house1 : a zone : ok
= house2 : a zone : ok
= house3 : a zone : ok
Spread over zones, against a power failure. Go to another region when your customers are far away.
> office tokyo : closer to the customer : ok
