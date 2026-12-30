package com.jk.explore.aws.lambda;

import com.fasterxml.jackson.databind.JsonNode;

/** One night in a small hotel. The porter sleeps until somebody rings the bell. */
public final class NightPorter {

    private NightPorter() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (LambdaRuntime porter = new LambdaRuntime(10)) {
            story.moment("A BELL AT NIGHT");
            JsonNode ada = porter.ring("Ada", "the key");
            story.say("Ada rings: " + ada.get("answer").asText());

            story.moment("THE PORTER STAYS AWAKE FOR A WHILE");
            story.say("for Ada he had to get dressed first: " + ada.get("gotDressed").asBoolean());
            JsonNode carl = porter.ring("Carl", "a towel");
            story.say("Carl rings right after her, dressing again: " + carl.get("gotDressed").asBoolean());
            story.say("guests this porter remembers: " + carl.get("guests").asInt());

            story.moment("TWO BELLS AT THE SAME TIME");
            try (LambdaRuntime second = new LambdaRuntime(10)) {
                JsonNode dora = second.ring("Dora", "a pillow");
                story.say("a second porter comes for Dora, he had to get dressed: " + dora.get("gotDressed").asBoolean());
                story.say("guests he remembers: " + dora.get("guests").asInt() + ", he has never heard of Ada");
            }

            story.moment("A WISH THAT CANNOT BE GRANTED");
            JsonNode moon = porter.ring("Emil", "the moon");
            story.say("Emil wants the moon: " + moon.get("errorType").asText() + ", " + moon.get("errorMessage").asText());
            story.say("the next guest is not harmed: " + porter.ring("Fay", "the key").get("answer").asText());

            story.moment("A STORY THAT TAKES TOO LONG");
            story.say("Gus wants a long story, after ten seconds: " + (porter.takesTooLong("Gus", "a long story") ? "stopped" : "still talking"));
            JsonNode hana = porter.ring("Hana", "the key");
            story.say("Hana rings, the porter had to get dressed again: " + hana.get("gotDressed").asBoolean());
            story.say("guests he remembers now: " + hana.get("guests").asInt() + ", the others are forgotten");
        }

        story.moment("WHAT THE NIGHT COSTS");
        story.say("300 guests, a fifth of a second each, half a gigabyte: " + Bill.gigabyteSeconds(300, 0.2, 0.5) + " gigabyte-seconds");
        story.say("a porter who sits there all night, 8 hours:            " + Bill.gigabyteSeconds(1, 8 * 3600, 0.5) + " gigabyte-seconds");
        return story.text();
    }
}
