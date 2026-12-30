package com.jk.explore.aws.secrets;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.InvalidRequestException;
import software.amazon.awssdk.services.ssm.SsmClient;
import software.amazon.awssdk.services.ssm.model.ParameterType;

/** Behind a bookshop there is a small jazz club. Whoever knows the password may come in, and the password changes. */
public final class SecretClub {

    private static final Region HERE = Region.EU_WEST_1;

    private SecretClub() {
    }

    public static void main(String[] args) {
        System.out.print(run());
    }

    public static String run() {
        Story story = new Story();
        AtomicLong minutes = new AtomicLong();
        try (LocalCloud cloud = new LocalCloud();
                SecretsManagerClient safe = cloud.client(SecretsManagerClient.builder(), HERE);
                SsmClient board = cloud.client(SsmClient.builder(), HERE)) {
            safe.createSecret(s -> s.name(Rotation.SECRET).secretString("silver owl"));
            Rotation rotation = new Rotation(safe);
            Door door = new Door("silver owl");

            story.moment("NOT WRITTEN ON THE DOOR");
            Doorman tom = new Doorman(() -> rotation.read(Rotation.CURRENT), minutes::get);
            story.say("Tom, the messenger, asks the safe for 'club/door', and says at the door: " + tom.password());
            story.say("the door opens: " + door.opens(tom.password()));

            story.moment("A NEW PASSWORD, WITHOUT CLOSING THE CLUB");
            rotation.prepare("blue lantern");
            story.say("a new one is prepared, but everybody still gets: " + rotation.read(Rotation.CURRENT));
            door.learn(rotation.read(Rotation.PENDING));
            story.say("the door learns it, somebody tries it out: " + door.opens(rotation.read(Rotation.PENDING)));
            rotation.finish();
            story.say("only now do the labels move, everybody gets: " + rotation.read(Rotation.CURRENT));

            story.moment("THE GUEST WHO IS A LITTLE LATE");
            story.say("a guest comes with the old one: " + door.opens(rotation.read(Rotation.PREVIOUS)));
            rotation.prepare("green piano");
            door.learn(rotation.read(Rotation.PENDING));
            rotation.finish();
            story.say("after the next change, 'silver owl' still opens: " + door.opens("silver owl"));

            story.moment("TOM HAS A GOOD MEMORY");
            story.say("Tom does not ask the safe every time, he remembers: " + tom.password() + ", the door opens: " + door.opens(tom.password()));
            minutes.addAndGet(60);
            story.say("after an hour he asks again: " + tom.password() + ", the door opens: " + door.opens(tom.password()));
            story.say("questions to the safe: " + tom.questions());

            story.moment("THE BOARD IN THE HALL");
            write(board, "/club/opens", "20:00");
            write(board, "/club/music/band", "Trio Nora");
            write(board, "/club/music/until", "01:00");
            story.say("not everything is a secret, on the board stands:");
            board.getParametersByPath(p -> p.path("/club").recursive(true)).parameters()
                    .forEach(line -> story.say("- " + line.name() + " = " + line.value()));
            write(board, "/club/opens", "21:00");
            story.say("opens later today: " + read(board, "/club/opens") + ", and before that it was: " + read(board, "/club/opens:1"));

            story.moment("THROWN AWAY BY MISTAKE");
            safe.deleteSecret(d -> d.secretId(Rotation.SECRET).recoveryWindowInDays(7L));
            story.say("the secret is thrown away, can it be read: " + readable(rotation));
            safe.restoreSecret(r -> r.secretId(Rotation.SECRET));
            story.say("taken out of the bin within seven days: " + rotation.read(Rotation.CURRENT));
            story.say("all passwords of the evening: " + List.of("silver owl", "blue lantern", "green piano"));
        }
        return story.text();
    }

    private static void write(SsmClient board, String name, String value) {
        board.putParameter(p -> p.name(name).value(value).type(ParameterType.STRING).overwrite(true));
    }

    private static String read(SsmClient board, String name) {
        return board.getParameter(p -> p.name(name)).parameter().value();
    }

    private static boolean readable(Rotation rotation) {
        try {
            rotation.read(Rotation.CURRENT);
            return true;
        } catch (InvalidRequestException inTheBin) {
            return false;
        }
    }
}
