title KMS
sub A small perfumery, secret formulas, and a master key in the bank.
node owner 0 0 👩‍🔬 Owner
node apprentice 0 2 🧑‍🎓 Apprentice
node bank 2 0 🏦 Bank (KMS)
node box 1 1 📦 Box
node small 2 1 🗝️ Small key
node book 1 2 📕 Book of formulas

# A Key That Never Leaves the Bank
A small perfumery lives from its secrets. How much rose, how much cedar. Where do you keep something like that?
The owner takes the note to the bank. There, it is locked with the master key.
> owner bank : please lock this
> bank box : locked : ok
The box goes back home. But the key stays at the bank. Always.
= bank : the key stays here : ok
= box : nobody can read it : ok
To open it, she has to go to the bank again, and the bank looks who is asking.
> owner bank : please open this
> bank owner : rose 3, cedar 1 : ok

# A Book Is Too Big for the Counter
Then she comes with the whole book. Ten thousand letters. The bank shakes its head. The counter is only made for small notes.
x owner bank : the whole book : bad
But there is another way. The bank makes a small key, and hands it out twice. Once open, and once locked.
> bank small : one open, one locked
> small owner : for you
At home she locks the book with the open key, and then throws that key away. The locked one stays beside the book.
> owner book : locked at home : ok
= book : with the locked key beside it : ok
Whoever steals both has only locked things. And if she wants to read the book, the bank only has to unlock the small key.
> small bank : please unlock this
> bank owner : the small key, open : ok
> owner book : open : ok

# A Label That Must Be Right
On every box, there is a label. Winter perfume. The bank remembers it while locking.
> owner bank : lock this, label: winter
> bank box : winter : ok
Then somebody mixes up the boxes, and asks for summer. The bank does not open it.
> owner bank : open it, label: summer
> bank owner : the label is wrong : bad
And if somebody has scratched at the box, even at one single letter, the bank notices that too.
= box : scratched : bad
> bank owner : this was changed : bad

# The Apprentice
There is an apprentice in the shop, who may put new formulas into boxes. But not open old ones.
> apprentice bank : please lock this
> bank box : locked : ok
> apprentice bank : and open that one
> bank apprentice : no : bad
To lock and to open are two different permissions. That is very useful. A machine that only collects things never has to be able to read them.

# A New Lock, and the Old Boxes
After some time, the bank renews the master key. Do all the boxes have to be packed again?
= bank : a new master key : ok
No. The bank also keeps the old ones, and knows which box belongs to which.
> owner bank : a box from last year
> bank owner : no problem : ok

# Closed, but Not Thrown Away
One day the shop does not need the key any more. First, it is only switched off.
= bank : switched off : amber
> owner bank : open this, please
> bank owner : the key is off : bad
That can be undone in a second. But throwing it away is for ever. All boxes that were locked with it would stay closed. So the bank waits a week.
= bank : waiting for a week : amber
And really, somebody remembers the boxes in the cellar.
= box : we still need them : amber
> owner bank : stop, keep the key! : ok

# Only at the Real AWS ~
The locks in our story really work. But our bank is only a program on this computer, and the key lies in its memory.
= bank : here: only a program : amber
At Amazon, the key is in a machine that gives it to nobody. There, every single visit to the bank is also written into a book.
= box : who opened it? In the book. : ok
And there, a key that is waiting to be thrown away does not open anything any more. Our stand-in still does that, so we did not show it.
= small : waiting key: opens nothing : amber

# What to Remember ~
The master key never leaves the bank. For big things, take a small key, and keep it only in its locked form.
= bank : the key stays here : ok
> bank small : for big things : ok
To lock and to open are two permissions. And before a key is thrown away, somebody should look into the cellar.
= box : still needed? : amber
