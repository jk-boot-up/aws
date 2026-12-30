title Secrets Manager
sub A jazz club behind a bookshop, and a password that keeps changing.
node tom 0 0 🏃 Tom, the messenger
node guest 0 2 🎩 A late guest
node safe 1 0 🔐 Safe (Secrets Manager)
node door 2 1 🚪 Door
node board 1 2 📋 Board (Parameter Store)
node bin 2 0 🗑️ Bin

# Not Written on the Door
Behind a bookshop, there is a small jazz club. At the door, you have to say a password.
Tom carries messages in and out. Does he have the password on a note in his pocket? No. He asks the safe for it, by its name.
> tom safe : club door, please
> safe tom : silver owl : ok
> tom door : silver owl
> door tom : come in : ok
If somebody finds Tom's jacket, there is nothing in it.

# A New Password, without Closing the Club
Tonight there is a new password. But how do you change it, without anybody standing outside?
First, the new one is put into the safe. With a label that says, not yet.
= safe : new: blue lantern, not yet : amber
> safe tom : silver owl, as before : ok
Then the door learns it. And somebody tries it out.
> safe door : learn: blue lantern
= door : blue lantern works : ok
Only now does the label move. From this moment, everybody gets the new one.
= safe : now: blue lantern : ok
> safe tom : blue lantern : ok
Prepare, learn, try, and only then switch over. The club was open all the time.

# The Guest Who Is a Little Late
A guest has been standing at the bar next door for a long time, and still has the old password. Is the door closed now?
> guest door : silver owl?
> door guest : just in time : ok
The door knows two. The newest one, and the one before. So nobody has to change in the same second.
But then the password changes again. Now silver owl is too old.
= door : green piano, blue lantern
> guest door : silver owl?
> door guest : sorry, no : bad

# Tom Has a Good Memory
Tom does not run to the safe every time. That would be slow. He remembers the password for an hour.
= tom : silver owl, I know it : amber
But meanwhile, it was changed twice. And this time he stands outside.
> tom door : silver owl
> door tom : no : bad
After an hour he asks again, and everything is fine.
> tom safe : club door, please
> safe tom : green piano : ok
> tom door : green piano : ok
To remember is good. But whoever is refused should ask again at once, and not wait for the hour to end.

# The Board in the Hall
Not everything is a secret. When does the club open? Who is playing tonight? That stands on the board in the hall.
> tom board : everything about the club
> board tom : opens, band, until when : ok
The lines are in order, like folders. Club, music, band.
= board : opens: 20:00
And if somebody changes a line, the board still knows what was there before.
= board : opens: 21:00, before: 20:00 : ok

# Thrown Away by Mistake
Somebody tidies up, and throws the password of the door away.
> safe bin : club door : bad
> tom safe : club door, please
> safe tom : it is in the bin : bad
Luckily, the bin is not emptied for some days. In our case, seven. So it can be taken out again.
> bin safe : back again : ok
> safe tom : green piano : ok

# Only at the Real AWS ~
In our story, the program itself changed the password. At Amazon, a clock does that, for example every month.
= safe : no clock here : amber
There, everything in the safe is locked, and every question is written down. Our stand-in keeps the passwords in the open. Never put a real one in there.
= tom : no real passwords here! : bad
And there, the safe costs a little money. The board in the hall is free, as long as the lines are short.
= board : free, for short lines : ok

# What to Remember ~
A password does not belong in the program. The program asks for it, by name.
> tom safe : by name : ok
And when it changes, first prepare, then learn, try, and only then switch over. As long as the old one still works for a while, nobody will notice.
= door : the newest, and the one before : ok
