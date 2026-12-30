title Load balancers
sub A big barber shop, and a host at the door who knows every chair.
node customers 0 1 🧔 Customers
node host 1 1 🤵 Host (load balancer)
node anna 2 0 💇 Anna
node bert 2 1 💈 Bert
node cora 2 2 ✂️ Cora
node dino 1 0 🎈 Dino, upstairs
node emma 1 2 🌱 Emma, on trial

# One Door, Three Chairs
In this barber shop there are three chairs. But only one door. And at the door stands a host.
> customers host : a haircut, please
> host anna : for you : ok
> host bert : for you : ok
> host cora : for you : ok
Six customers come, and each barber gets two of them. Nobody outside has to know how many chairs there are.
= anna : 2 customers
= bert : 2 customers
= cora : 2 customers

# A Barber Feels Ill
From time to time, the host asks everybody. Are you well? Today, Bert does not look good.
> host bert : are you well?
> bert host : not really : bad
One bad answer is not enough. Perhaps he only had to cough. But then he says it again.
> host bert : are you well?
> bert host : no : bad
Now he gets no more customers. Anna and Cora share them.
= bert : a break : amber
> host anna : 3 customers
> host cora : 3 customers
Later, he feels better. After two good answers he is back.
> bert host : I am well! : ok
= bert : 2 customers again : ok

# Children Go Upstairs
Upstairs there is a room with balloons, for children. The host has a list with rules, and reads it from top to bottom.
> customers host : first haircut, a child
> host dino : up the stairs : ok
If nothing on the list fits, the last line counts. Everybody else, to the hall.
> customers host : a haircut
> host anna : this way : ok
So one door can lead to very different rooms.

# A New Barber on Trial
Emma has just started. Is she good? The host does not want to risk the whole day. So she gets one of ten beards.
> customers host : 100 beards
> host emma : 10 of them : ok
> host anna : the rest
If something goes wrong, only a few have noticed. And if it goes well, she gets more tomorrow.
= emma : 1 of 10, for now : ok
With new programs, you should do exactly the same.

# The Same Chair as Last Time
Some customers always want the same barber. So they get a small slip of paper when they leave.
> host customers : a slip: Anna
> customers host : here is my slip
> host anna : as always : ok
That is handy. But what if Anna is not there one day? Then nobody else knows how they like their hair.
= anna : only I know it : amber
It is better to write it down where all of them can read it.

# Nobody Leaves Half Shaved
It is evening, and Cora wants to go home. But there is still somebody in her chair.
> customers host : my slip: Cora
> host cora : this way
= cora : still at work : amber
The host sends her nobody else. New customers go to Anna and Bert.
> host anna : 3 customers
> host bert : 3 customers
And Cora finishes in peace. Only then does she take her coat.
> cora customers : finished! : ok
- cora
That is how you exchange servers in the middle of the day, and nobody notices.

# Only at the Real AWS ~
The barbers here are real little web servers. But the host is our own program. The free stand-in only keeps the list of rules.
= host : played by our program : amber
It also claims that everybody is always well, without asking. We do not believe it.
= bert : always well? no : bad
At the real Amazon, the host stands in at least two buildings, gets bigger when many people come, and also takes care of the lock on the door.
= customers : with a padlock: https : ok

# What to Remember ~
One door outside, many chairs inside. And somebody who asks whether everybody is well.
> host anna : are you well? : ok
> host bert : are you well? : ok
Try out new things with a few visitors. And never pull a chair away while somebody is sitting in it.
> host emma : 1 of 10 : ok
