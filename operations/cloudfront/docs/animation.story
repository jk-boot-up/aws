title CloudFront and Route 53
sub One newspaper, readers all over the world, and a kiosk in every city.
node readers 0 0 🗾 Readers in Tokyo
node lima 0 2 🏔️ Readers in Lima
node kiosk1 1 0 📰 Kiosk in Tokyo
node kiosk2 1 2 📰 Kiosk in Lima
node house 2 1 🏭 Printing house by the river
node hill 2 2 🏠 House on the hill
node sign 1 1 🪧 Sign (Route 53)

# A Kiosk in Every City
A newspaper is printed in one place. But people read it in Tokyo, and in Lima. Should all of them travel to the printing house?
In every city, there is a kiosk. The first reader asks, and the page is fetched. That takes a while.
> readers kiosk1 : the front page
> kiosk1 house : the front page
> house kiosk1 : sunny in May
> kiosk1 readers : here it is : ok
The second reader gets it at once. And the thousandth as well.
> readers kiosk1 : the front page
> kiosk1 readers : at once : ok
> lima kiosk2 : the front page
> kiosk2 lima : at once : ok
Two thousand readers. And how many trips to the printing house? Two.
= house : 2 trips : ok

# Yesterday's Paper
Then a new front page is printed. Rain in May. And what do they read in Tokyo?
= house : rain in May
> readers kiosk1 : the front page
> kiosk1 readers : sunny in May : bad
The kiosk does not know that there is a new one. It keeps a page for one day.
= kiosk1 : kept for a day : amber
The next morning, it asks again.
> kiosk1 house : anything new?
> house kiosk1 : rain in May : ok

# A Mistake on the Front Page
But some mistakes cannot wait for a day. Snow, in May? Yes, really.
= house : snow in May
So all the kiosks get a call. Throw the front page away, please.
> house kiosk1 : throw it away
+ house kiosk2 : throw it away
> kiosk1 house : the front page
> house kiosk1 : snow in May : ok
That works. But it is much easier if every new picture gets a new name. Then nobody has an old one.
= house : picture 1, picture 2 : ok

# Only for Subscribers
The crossword is only for people who have paid. But the kiosk does not know the customers. What now?
> readers kiosk1 : the crossword
> kiosk1 readers : where is your ticket? : bad
The newspaper gives out tickets. On each one stands which page, and until when. And there is a stamp on it.
> house readers : a ticket, for one hour
> readers kiosk1 : my ticket
> kiosk1 readers : here is the crossword : ok
The kiosk only knows what the stamp looks like. It does not have to ask anybody. If somebody writes another page on it, or comes two hours later, it does not work.
> readers kiosk1 : the same ticket, later
> kiosk1 readers : too late : bad

# Where Is the Paper Today?
How do the kiosks find the printing house? At the crossroads, there is a sign.
> kiosk2 sign : to the paper?
> sign kiosk2 : by the river : ok
Then the river rises. The sign asks from time to time whether everybody is well. The house by the river does not answer.
! house
x sign house : are you well? : bad
* hill
= sign : now: to the hill : ok
> kiosk2 sign : to the paper?
> sign kiosk2 : up the hill : ok
But whoever has just read the sign remembers it. For one minute, they still walk to the river.
= kiosk1 : still by the river? : amber

# Only at the Real AWS ~
All of these kiosks are on one small computer. You cannot see here how fast it is, or how far away Lima is.
^ house
= kiosk1 : no distance here : amber
Only the tickets are real, and the plan of the signs. Everything else is played by our own program.
= sign : played by our program : amber
At the real Amazon, there are hundreds of kiosks. This is one of the few topics that you only understand with a real account, and with a friend who lives far away.
= lima : ask a friend : ok

# What to Remember ~
Keep copies close to the readers, and say how long they are good for.
> kiosk1 readers : at once : ok
> kiosk2 lima : at once : ok
A new picture gets a new name. And make sure that the sign is not remembered for too long, before you move house.
= sign : 1 minute : ok
