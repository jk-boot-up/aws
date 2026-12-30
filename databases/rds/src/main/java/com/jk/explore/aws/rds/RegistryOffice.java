package com.jk.explore.aws.rds;

import java.sql.SQLException;
import java.util.List;
import org.testcontainers.containers.Network;

/** The registry office of a small town. Who married whom stands in one big book, and that book must never be lost. */
public final class RegistryOffice {

    private RegistryOffice() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (Network network = Network.newNetwork(); Office office = new Office(network)) {
            story.moment("A BOOK THAT SOMEBODY ELSE LOOKS AFTER");
            office.write("CREATE TABLE marriages (year int, couple text PRIMARY KEY)");
            List.of("Rose and Tom", "Ida and Max", "Eva and Paul").forEach(couple -> marry(office, 2023, couple));
            story.say("couples in the book: " + office.count());

            story.moment("A SECOND CLERK WRITES ALONG");
            office.addSecondClerk();
            marry(office, 2024, "Lea and Jan");
            story.say("a second clerk in another house writes every line too, connected as: " + office.secondClerkIs());
            story.say("only when both have written it, the couple hears: congratulations");

            story.moment("FIRE IN THE OFFICE");
            office.fire();
            story.say("somebody wants to marry right now: " + attempt(() -> office.write(line(2025, "Mia and Leo"))));
            office.secondClerkTakesOver();
            story.say("the second clerk takes over, under the same address");
            story.say("the couple tries again: " + attempt(() -> office.write(line(2025, "Mia and Leo"))));
            story.say("couples in the book: " + office.count() + ", nobody was lost");

            story.moment("A READING ROOM");
            ReadingRoom room = office.openReadingRoom();
            story.say("a copy for curious visitors, couples in it: " + room.count());
            story.say("somebody wants to write in it: " + attempt(() -> room.write(line(1800, "a joke"))));
            room.copyingStops();
            marry(office, 2025, "Ada and Kim");
            story.say("the copyist has a cup of tea, office: " + office.count() + ", reading room: " + room.count());
            room.copyingGoesOn(office.count());
            story.say("a little later,                office: " + office.count() + ", reading room: " + room.count());
            room.close();

            story.moment("A WHOLE YEAR CROSSED OUT");
            String photo = office.photograph();
            marry(office, 2026, "Zoe and Ben");
            office.write("DELETE FROM marriages WHERE year = 2025");
            story.say("somebody has crossed out 2025, couples in the book: " + office.count());
            story.say("the second clerk would have crossed it out as well: a copy is not a backup");
            try (NewBook restored = office.fromPhotograph(photo)) {
                story.say("a new book is made from the photograph of this morning: " + restored.count());
                story.say("the book in the office is still the same: " + office.count());
                restored.couplesOf(2025).forEach(couple -> marry(office, 2025, couple));
            }
            story.say("the missing ones are copied back: " + office.count() + ", and Zoe and Ben are still there: " + office.contains("Zoe and Ben"));
        }
        return story.text();
    }

    private static void marry(Office office, int year, String couple) {
        try {
            office.write(line(year, couple));
        } catch (SQLException unexpected) {
            throw new IllegalStateException(unexpected);
        }
    }

    private static String line(int year, String couple) {
        return "INSERT INTO marriages VALUES (%d, '%s')".formatted(year, couple);
    }

    private static String attempt(Attempt attempt) {
        try {
            attempt.run();
            return "congratulations";
        } catch (SQLException refused) {
            return new Trouble(refused.getSQLState()).advice();
        }
    }

    @FunctionalInterface
    private interface Attempt {
        void run() throws SQLException;
    }
}
