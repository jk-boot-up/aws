title RDS and Aurora
sub A registry office, one big book, and a fire that must not cost a single line.
node couple 0 0 💍 A couple
node office 1 0 🏛️ Office
node book 2 0 📗 The book
node second 2 1 📗 Second clerk
node visitor 0 2 🧐 A visitor
node room 1 2 📖 Reading room
node photo 2 2 📸 Photograph

# A Book That Somebody Else Looks After
In the registry office of a small town, there is one big book. Who married whom. Rose and Tom. Ida and Max.
> couple office : we want to marry
> office book : one more line : ok
You could look after such a book yourself. Dust it, repair it, watch it at night. Or you give that work to somebody else. You only write in it, and read.
= book : 3 couples, looked after : ok

# A Second Clerk Writes Along
But what if something happens to the book? So there is a second clerk, in another house. That clerk writes every single line too.
> couple office : we want to marry
> office book : Lea and Jan
+ office second : Lea and Jan
Only when both have written it down, the couple hears, congratulations.
> second office : written
> office couple : congratulations! : ok
That takes a tiny bit longer. But now there is no line that stands in one book only.
= second : always complete : ok

# Fire in the Office
And then it burns. The book is gone.
! book
= book : burnt : bad
At this very moment, Mia and Leo want to marry.
> couple office : we want to marry
> office couple : no answer : bad
Now the second clerk takes over. The address of the office stays the same. Nobody has to learn a new one.
= second : now this is the book : ok
Mia and Leo simply try again.
> couple office : once more?
> office second : Mia and Leo : ok
> office couple : congratulations! : ok
Five couples are in the book. Nobody was lost.

# A Reading Room
Many people only want to look something up. They should not disturb anybody in the office. For them, there is a copy.
> second room : line by line
> visitor room : who married whom?
> room visitor : 5 couples : ok
Nobody may write there. And nobody waits for the copyist. Sometimes, there is a cup of tea first.
= room : a cup of tea : amber
= second : 6 couples
> visitor room : how many now?
> room visitor : 5 : amber
A little later, it is right again. So if you have just written something and want to see it at once, ask in the office.
> second room : the missing line : ok

# A Whole Year Crossed Out
This morning, somebody took a photograph of all the pages.
> second photo : click : ok
Then, by mistake, somebody crosses out a whole year.
= second : 2025 is gone! : bad
Can the second clerk help? No. A clerk who writes along also crosses out along. A copy is not a backup.
But there is the photograph. And from it, a new book is made. The one in the office stays as it is.
= photo : a new book: 6 couples : ok
From there, the missing lines are copied back. And whoever married after the photograph is still there too.
> photo second : the lines of 2025 : ok
= second : 7 couples : ok

# Only at the Real AWS ~
The books in this story are real databases. But here, our own program noticed the fire, and called the second clerk.
= office : played by our program : amber
At the real Amazon, that happens by itself. It takes a minute or two, and then a new second clerk is hired.
= second : in 1 or 2 minutes : amber
And there, a photograph is not taken only once a day. You can go back to almost every moment of the last weeks.
= photo : almost every moment : ok

# What to Remember ~
The second clerk is there for the fire. The reading room is there for the many readers. And the photograph is there for mistakes.
= second : for the fire : ok
= room : for readers : ok
= photo : for mistakes : ok
You need all three of them, because none can do the work of another. And your program has to try again when nobody answers.
> couple office : once more? : ok
