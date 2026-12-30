package com.jk.explore.aws.cognito;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AttributeType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AuthFlowType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AuthenticationResultType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.ExplicitAuthFlowsType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.InvalidPasswordException;
import software.amazon.awssdk.services.cognitoidentityprovider.model.NotAuthorizedException;
import software.amazon.awssdk.services.cognitoidentityprovider.model.UserNotConfirmedException;

/** A climbing hall. The reception knows all members, and every climber gets a wristband that the hall can check by itself. */
public final class ClimbingHall {

    private static final String MIA = "mia";
    private static final String PASSWORD = "Red-rope-and-chalk-7";

    private final Story story = new Story();
    private final CognitoIdentityProviderClient reception;
    private final String pool;
    private final String app;

    private ClimbingHall(CognitoIdentityProviderClient reception) {
        this.reception = reception;
        pool = reception.createUserPool(p -> p.poolName("climbing-hall")
                .policies(rules -> rules.passwordPolicy(password -> password.minimumLength(12).requireNumbers(true)))).userPool().id();
        app = reception.createUserPoolClient(c -> c.userPoolId(pool).clientName("hall-app")
                .explicitAuthFlows(ExplicitAuthFlowsType.ALLOW_USER_PASSWORD_AUTH, ExplicitAuthFlowsType.ALLOW_REFRESH_TOKEN_AUTH))
                .userPoolClient().clientId();
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        try (LocalCloud cloud = new LocalCloud();
                CognitoIdentityProviderClient reception = cloud.client(CognitoIdentityProviderClient.builder(), Region.EU_WEST_1);
                HttpClient http = HttpClient.newHttpClient()) {
            ClimbingHall hall = new ClimbingHall(reception);
            String keys = http.send(HttpRequest.newBuilder(cloud.address().resolve("/" + hall.pool + "/.well-known/jwks.json")).build(),
                    BodyHandlers.ofString()).body();
            return hall.tell(new Turnstile(keys, "https://cognito-idp.eu-west-1.amazonaws.com/" + hall.pool, hall.app));
        }
    }

    private String tell(Turnstile turnstile) {
        Instant now = Instant.now();

        story.moment("A NEW MEMBER");
        story.say("Mia wants the password 'rope': " + signUp("rope"));
        story.say("a longer one: " + signUp(PASSWORD));
        story.say("she wants to climb at once: " + logIn(PASSWORD));
        reception.confirmSignUp(c -> c.clientId(app).username(MIA).confirmationCode("123456"));
        story.say("after the code from her letter: " + logIn(PASSWORD));

        story.moment("A WRISTBAND INSTEAD OF A PASSWORD");
        story.say("with a wrong password: " + logIn("Blue-rope-and-chalk-7"));
        AuthenticationResultType first = wristband();
        Wristband band = Wristband.read(first.accessToken());
        story.say("the wristband says who: " + band.name() + ", for how long: " + first.expiresIn() / 60 + " minutes");
        story.say("anybody can read it, does it contain the password: " + band.text().contains(PASSWORD));

        story.moment("THE HALL CHECKS IT ALONE");
        story.say("the turnstile knows the stamp of the reception, and lets her in: " + turnstile.check(first.accessToken(), now));

        story.moment("SOMEBODY HELPS WITH A PEN");
        String forged = band.with("\"username\":\"mia\"", "\"username\":\"max\"");
        story.say("somebody writes another name on it: " + Wristband.read(forged).name());
        story.say("the turnstile: " + turnstile.check(forged, now));

        story.moment("ONLY FOR TRAINERS");
        story.say("Mia at the door of the store room: " + turnstile.checkGroup(first.accessToken(), "trainers", now));
        reception.createGroup(g -> g.userPoolId(pool).groupName("trainers"));
        reception.adminAddUserToGroup(g -> g.userPoolId(pool).username(MIA).groupName("trainers"));
        story.say("now she is a trainer, with the old wristband:  " + turnstile.checkGroup(first.accessToken(), "trainers", now));
        String second = wristband().accessToken();
        story.say("now she is a trainer, with a new wristband:    " + turnstile.checkGroup(second, "trainers", now));

        story.moment("WHEN THE HOUR IS OVER");
        Instant later = now.plus(Duration.ofMinutes(61));
        story.say("an hour later: " + turnstile.check(first.accessToken(), later));
        boolean renewed = reception.initiateAuth(a -> a.clientId(app).authFlow(AuthFlowType.REFRESH_TOKEN_AUTH)
                .authParameters(Map.of("REFRESH_TOKEN", first.refreshToken()))).authenticationResult().accessToken() != null;
        story.say("the slip for renewing gets her a new one, without a password: " + renewed);

        story.moment("A LOST WRISTBAND");
        String lost = wristband().accessToken();
        reception.adminUserGlobalSignOut(s -> s.userPoolId(pool).username(MIA));
        story.say("Mia reports it, the reception accepts it: " + receptionAccepts(lost));
        story.say("the turnstile, which asks nobody: " + turnstile.check(lost, now));
        return story.text();
    }

    private String signUp(String password) {
        try {
            reception.signUp(s -> s.clientId(app).username(MIA).password(password)
                    .userAttributes(AttributeType.builder().name("email").value("mia@example.com").build()));
            return "accepted";
        } catch (InvalidPasswordException tooEasy) {
            return "too easy to guess";
        }
    }

    private String logIn(String password) {
        try {
            logInWith(password);
            return "welcome";
        } catch (UserNotConfirmedException unknown) {
            return "please confirm your address first";
        } catch (NotAuthorizedException wrong) {
            return "sorry, no";
        }
    }

    private AuthenticationResultType wristband() {
        return logInWith(PASSWORD);
    }

    private AuthenticationResultType logInWith(String password) {
        return reception.initiateAuth(a -> a.clientId(app).authFlow(AuthFlowType.USER_PASSWORD_AUTH)
                .authParameters(Map.of("USERNAME", MIA, "PASSWORD", password))).authenticationResult();
    }

    private boolean receptionAccepts(String token) {
        try {
            reception.getUser(u -> u.accessToken(token));
            return true;
        } catch (NotAuthorizedException reported) {
            return false;
        }
    }
}
