package com.jk.explore.aws.elasticache;

import java.time.Duration;
import java.util.stream.IntStream;
import org.testcontainers.containers.Network;
import redis.clients.jedis.RedisClient;
import redis.clients.jedis.exceptions.JedisDataException;
import redis.clients.jedis.params.SetParams;

/** A bird park. Visitors ask the guide, the guide looks at a board, and only when nothing stands there, in the big book. */
public final class BirdPark {

    private BirdPark() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (Network network = Network.newNetwork(); Boards boards = new Boards(network)) {
            BigBook book = new BigBook();
            Guide guide = new Guide(boards::front, book, Duration.ofSeconds(1));

            story.moment("THE SAME QUESTION ALL DAY");
            IntStream.range(0, 100).forEach(visitor -> guide.ask("feeding of the penguins"));
            story.say("a hundred visitors ask: when are the penguins fed? " + guide.ask("feeding of the penguins"));
            story.say("the big book was opened: " + book.opened() + " time");

            story.moment("AN ANSWER THAT GETS OLD");
            book.change("feeding of the penguins", "at four");
            story.say("the time has changed, the guide still says: " + guide.ask("feeding of the penguins"));
            Thread.sleep(1_100);
            story.say("a second later the note has fallen off:     " + guide.ask("feeding of the penguins"));
            book.change("feeding of the penguins", "at five");
            guide.wipe("feeding of the penguins");
            story.say("changed again, and wiped off at once:       " + guide.ask("feeding of the penguins"));

            story.moment("A SECOND BOARD AT THE BACK DOOR");
            boards.front().set("the owl", "is asleep");
            boards.waitUntilCopied();
            story.say("written at the front, read at the back: the owl " + boards.back().get("the owl"));
            story.say("somebody wants to write at the back: " + write(boards.back(), "the owl", "is awake"));

            story.moment("THE BOARD IS FULL");
            boards.makeSmall();
            story.say("notes without an end, how many until nothing fits any more: " + (fill(boards, null) ? "it never gets full" : "the board is full, no new note"));
            boards.front().flushAll();
            story.say("the same notes, each with an end: " + (fill(boards, 3_600L) ? "old ones make room for new ones" : "the board is full"));
            boards.makeBig();
            boards.front().flushAll();

            story.moment("THE BOARD FALLS OFF THE WALL");
            boards.front().set("visitors today", "499");
            guide.ask("feeding of the penguins");
            boards.waitUntilCopied();
            boards.lineIsCut();
            boards.front().set("visitors today", "500");
            boards.frontFallsDown();
            boards.backBecomesFront();
            story.say("the board at the back is now the one in front");
            story.say("visitors today, before: 500, now: " + boards.front().get("visitors today") + ", the last note was not copied yet");
            story.say("when are the penguins fed? " + guide.ask("feeding of the penguins") + ", that stands in the big book, whatever happens");
        }
        return story.text();
    }

    private static String write(RedisClient board, String note, String text) {
        try {
            board.set(note, text);
            return "done";
        } catch (JedisDataException refused) {
            return refused.getMessage().startsWith("READONLY") ? "refused, this one is only for reading" : refused.getMessage();
        }
    }

    /** Writes far more than fits. Says whether every note was taken. */
    private static boolean fill(Boards boards, Long seconds) {
        String text = "x".repeat(10_000);
        try {
            for (int i = 0; i < 2_000; i++) {
                boards.front().set("note " + i, text, seconds == null ? new SetParams() : new SetParams().ex(seconds));
            }
            return true;
        } catch (JedisDataException full) {
            return false;
        }
    }
}
