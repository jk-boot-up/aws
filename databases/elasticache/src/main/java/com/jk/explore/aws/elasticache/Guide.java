package com.jk.explore.aws.elasticache;

import java.time.Duration;
import java.util.function.Supplier;
import redis.clients.jedis.RedisClient;
import redis.clients.jedis.params.SetParams;

/** Looks at the board first. If nothing stands there, the guide opens the book, and writes the answer on the board for the next ones. */
final class Guide {

    private final Supplier<RedisClient> board;
    private final BigBook book;
    private final Duration noteLasts;

    Guide(Supplier<RedisClient> board, BigBook book, Duration noteLasts) {
        this.board = board;
        this.book = book;
        this.noteLasts = noteLasts;
    }

    String ask(String question) {
        String note = board.get().get(question);
        if (note != null) {
            return note;
        }
        String answer = book.look(question);
        board.get().set(question, answer, new SetParams().px(noteLasts.toMillis()));
        return answer;
    }

    void wipe(String question) {
        board.get().del(question);
    }
}
