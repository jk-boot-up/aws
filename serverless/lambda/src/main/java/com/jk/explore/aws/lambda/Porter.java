package com.jk.explore.aws.lambda;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import java.util.Map;

/** The function itself. This class runs inside Amazon's Lambda runtime, and not in the program that tells the story. */
public final class Porter implements RequestHandler<Map<String, String>, Map<String, Object>> {

    private boolean dressed;
    private int guests;

    @Override
    public Map<String, Object> handleRequest(Map<String, String> bell, Context context) {
        boolean gotDressed = !dressed;
        dressed = true;     // Stays as long as this porter is awake. Another porter knows nothing about it.
        guests++;
        String wish = bell.get("wish");
        if (wish.equals("the moon")) {
            throw new IllegalArgumentException("we do not have the moon");
        }
        if (wish.equals("a long story")) {
            tellALongStory();
        }
        return Map.of("answer", "good evening " + bell.get("guest") + ", here is " + wish, "gotDressed", gotDressed, "guests", guests);
    }

    private static void tellALongStory() {
        try {
            Thread.sleep(30_000);
        } catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
        }
    }
}
