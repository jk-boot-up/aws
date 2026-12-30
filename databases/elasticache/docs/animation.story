title ElastiCache
sub A bird park, one question a hundred times, and a board that is faster than the book.
node visitors 0 1 🧒 Visitors
node guide 1 1 🧑‍🌾 Guide
node book 1 0 📚 Big book (database)
node front 2 0 📋 Board (ElastiCache)
node back 2 2 📋 Board at the back door

# The Same Question All Day
In the bird park, everybody asks the same question. When are the penguins fed?
> visitors guide : the penguins?
The guide goes to the office, and opens the big book. That takes time.
> guide book : when?
> book guide : at three
But then the guide writes it on a board.
> guide front : penguins: at three : ok
> guide visitors : at three
The next visitor asks. And the next. A hundred of them. Now one look at the board is enough.
> visitors guide : the penguins?
> front guide : at three : ok
= book : opened once : ok

# An Answer That Gets Old
Then the time is changed. In the book, it says, at four. But the board does not know that.
= book : at four
= front : at three : bad
> guide visitors : at three? : bad
So every note falls off after a while. Then the guide has to look in the book again.
= front : the note has fallen off
> guide book : when?
> book guide : at four : ok
> guide front : penguins: at four : ok
And if it is urgent, whoever changes the book also wipes the board.
= book : at five
= front : wiped off : ok

# A Second Board at the Back Door
Many visitors come in at the back. So a second board hangs there, and everything is copied.
> guide front : the owl is asleep
> front back : the owl is asleep : ok
You can read at both of them. But write only at the front.
> guide back : the owl is awake?
> back guide : only for reading : bad

# The Board Is Full
A board is much smaller than a book. What happens when there is no more room?
If the notes have no end, nothing happens any more. Nobody knows which one may go. So nothing new is accepted.
> guide front : one more note
> front guide : no room : bad
= front : full : bad
If every note has an end, it is easy. Those that nobody has looked at for a long time make room.
> guide front : one more note
= front : an old one makes room : ok
So always write down how long a note is good for.

# The Board Falls off the Wall
Somebody counts the visitors on the board. Four hundred and ninety nine. That is copied to the back.
> guide front : visitors: 499
> front back : visitors: 499
Then number five hundred comes. And at that moment, the board falls off the wall.
> guide front : visitors: 500
x front back : visitors: 500 : bad
! front
The board at the back becomes the one in front. It goes on. But it says, four hundred and ninety nine.
= back : now in front : ok
= back : visitors: 499 : amber
One visitor is missing. And the penguins? They are fed at five, of course. That stands in the big book.
= book : penguins: at five : ok

# Only at the Real AWS ~
The boards are real. Two servers with the same program that Amazon uses.
^ front
= front : a real server : ok
But that the back one took over was done by our own program. At the real Amazon, it happens by itself, within seconds, and a new second board is put up.
= back : there: by itself : amber
We also cut the line on purpose, so that you can see what gets lost. In real life, you never know if the last note was copied.
= guide : the last note? who knows : amber

# What to Remember ~
On the board stands what is asked often. The truth is in the book.
> front guide : fast : ok
> book guide : and right : ok
Give every note an end. And never write anything on the board only, if it would hurt to lose it.
= front : every note has an end : ok
