title ECS and Fargate
sub A town in the snow, and three ploughs that must always be on the road.
node town 0 1 🏘️ Town
node depot 1 1 🏢 Depot (ECS)
node sheet 1 0 📄 Sheet
node one 2 0 🚜 Plough
node two 2 1 🚜 Plough
node three 2 2 🚜 Plough
node fresh 1 2 🚜 New plough

# One Sheet for Every Plough
It is snowing in the mountains. The town needs snowploughs. What exactly is a plough? That is written on a sheet. Which machine, how much fuel, and what it has to do.
= sheet : page 1: machine, fuel, work
Nobody is driving yet. A sheet is only a sheet.
= depot : on the road: 0
And if something changes, nobody crosses anything out. A new page is added.

# Three Ploughs, Always
The town says, we want three. Not, send one, and then another one. Just, three.
> town depot : 3 ploughs, always
The depot looks. Wanted, three. On the road, none. So it sends three.
> depot one : off you go : ok
> depot two : off you go : ok
> depot three : off you go : ok
= depot : wanted 3, there 3 : ok

# One Slides into the Ditch
Then it happens. One of them slides into the ditch.
! three
= three : in the ditch : bad
= depot : wanted 3, there 2 : amber
The depot does not ask why. It compares, and sends another one.
> depot fresh : off you go : ok
= depot : wanted 3, there 3 : ok
Nobody in the town had to call. That is the whole trick. Say what you want, and let somebody compare, again and again.

# Better Salt, without a Break
There is better salt. It stands on page two of the sheet. But the road must not be empty for a minute.
^ three
= sheet : page 2: better salt : ok
So first, a new plough goes out. Only when it is on the road, an old one comes home.
> depot fresh : with the new salt : ok
> one depot : I am coming home
And then the next one, until all of them have changed. At any moment, at least three were on the road.
= two : new salt : ok
= three : new salt : ok
= depot : never fewer than 3 : ok

# Salt That Ruins the Engine
Then comes page three. And that was not a good idea. The new plough does not even get out of the garage.
= sheet : page 3: cheap salt : bad
x depot fresh : off you go : bad
x depot fresh : once more : bad
x depot fresh : and again : bad
After three tries, the depot has had enough. It goes back to page two, by itself.
= sheet : back to page 2 : ok
And on the road? There, the three old ones were driving all the time. Nobody noticed anything.
= one : still driving : ok
= two : still driving : ok
= three : still driving : ok

# The Storm Is Over
The snow stops. Now, one is enough.
> town depot : 1 is enough
The other two are not simply switched off. They get a call, and may finish their street.
> depot two : please come home
> depot three : please come home
> two depot : back in the garage : ok
> three depot : back in the garage : ok
- two three
= depot : wanted 1, there 1 : ok

# Only at the Real AWS ~
The ploughs in this story are real containers, on your own computer. But the depot is our program. The free stand-in only keeps the sheets, and starts nothing.
= depot : played by our program : amber
At the real Amazon, the depot compares day and night. And with Fargate, you never see the garage.
= one : on a computer you never see : ok
But you have to switch on that it goes back by itself. And you pay for every second that a plough is on the road.
= sheet : switch on: going back : amber

# What to Remember ~
Do not say what should be done. Say what you want to have.
> town depot : 3, always : ok
Somebody compares, and replaces what is missing. New things come first, and only then do old things leave. And when a plough is called home, let it finish its street.
> depot fresh : first the new one : ok
> one depot : then the old one : ok
