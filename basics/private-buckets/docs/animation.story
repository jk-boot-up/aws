title Private Buckets
sub An inventor, a rented vault, and a window that was too wide.
node stranger 0 1 🕵️ Stranger
node inventor 1 0 👩‍🔬 Inventor
node vault 1 1 🏦 Vault (bucket)
node leaflets 2 0 📰 Leaflets
node drawings 2 1 📐 Drawings
node contracts 2 2 📜 Contracts

# Closed from the Start
An inventor rents a vault at Amazon. Into it go leaflets for everybody, and the secret drawing of a flying bicycle.
> inventor vault : leaflets, and a drawing
> vault leaflets : flying bicycle
> vault drawings : flying bicycle
A stranger comes by, without any key. The drawing? No. The leaflet? Also no.
x stranger vault : the drawing? : bad
x stranger vault : the leaflet? : bad
A new vault is closed for everybody. That is good.
= vault : closed : ok

# A Window for One Shelf
But the leaflets are made for reading. So the inventor hangs a note on the vault. Everybody may read what is on the shelf with the leaflets.
> inventor vault : everybody: the leaflets
> stranger vault : the leaflet?
> leaflets stranger : soon in your town! : ok
And the drawing? Still no.
x stranger vault : the drawing? : bad
= drawings : safe : ok

# The Window That Was Too Wide
One evening, the inventor is tired, and shortens the note. Everybody may read, star. A star means: everything.
> inventor vault : everybody: everything : amber
> stranger vault : the drawing?
> drawings stranger : wings, pedals, a bell : bad
Nothing broke. No alarm rang. This is how almost all the famous leaks happened.
= inventor : nobody told me : bad
So look at every note before you hang it up. Does it open everything? Then stop.
= vault : check: stop! : ok
The note is taken down, and the window is closed.
x stranger vault : the drawing? : ok

# A Lock on Every Drawer
The next drawing gets its own lock. The key belongs to the inventor, and not to the vault.
> inventor drawings : umbrella for two, locked : ok
= drawings : locked with our own key : ok
So one needs two things. The permission to open the drawer, and the permission to use the key.
= inventor : I decide about the key : ok

# Not Even the Inventor
And then there is a contract with the bicycle factory. By law, it has to be kept.
> inventor contracts : keep until this date
= contracts : cannot be thrown away : ok
In a bad mood, the inventor wants to throw it away for good.
x inventor contracts : throw it away! : bad
The vault refuses. It can be hidden, but it is still there.
= contracts : signed by both : ok

# Only at the Real AWS ~
Two things are different at the real Amazon, and both are important. The note with the star would have been refused. Every new vault has a bolt against it, and you would have to remove the bolt first.
= vault : a bolt against public notes : ok
In our stand-in, this bolt has no effect. So here, you only see what happens without it.
= stranger : here I got in : amber
And our stand-in only writes locked on the label. The real vault really locks.
= drawings : here only a label : amber

# What to Remember ~
A vault is closed. Leave it closed, and leave the bolt on.
= vault : closed, with a bolt : ok
Open one shelf at most, and look at every note before you hang it up. Beware of the star.
= leaflets : one shelf : ok
= drawings : never with a star : ok
