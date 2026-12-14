package ru.example.demo;

import java.util.Set;
import java.util.Locale;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SentimentAnalyzer {
    private static final Pattern TOKENS = Pattern.compile("[\\p{L}']+");
    private static final Set<String> POSITIVE = Set.of(
            "hello", "good", "great", "excellent", "love", "loved", "like", "happy", "wonderful",
            "awesome", "amazing", "best", "positive", "хорошо", "хороший", "отлично", "люблю",
            "нравится", "счастлив", "прекрасно", "замечательно", "радостно");
    private static final Set<String> NEGATIVE = Set.of(
            "bad", "awful", "hate", "hated", "sad", "terrible", "poor", "worst", "angry",
            "negative", "ужас", "плохо", "плохой", "ненавижу", "грустно", "ужасно", "отвратительно",
            "разочарован", "злой");
    private static final Set<String> NEGATIONS = Set.of(
            "not", "never", "no", "не", "нет", "никогда", "без");

    public HelloController.SentimentResult analyze(String text) {
        if (text == null || text.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Query text must not be empty");
        }
        if (text.length() > 2000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Text must be 2000 characters or fewer");
        }

        var matcher = TOKENS.matcher(text.toLowerCase(Locale.ROOT));
        int score = 0;
        int matched = 0;
        boolean negateNext = false;
        while (matcher.find()) {
            String token = matcher.group();
            if (NEGATIONS.contains(token)) {
                negateNext = true;
                continue;
            }
            int value = POSITIVE.contains(token) ? 1 : NEGATIVE.contains(token) ? -1 : 0;
            if (value != 0) {
                score += negateNext ? -value : value;
                matched++;
            }
            negateNext = false;
        }

        String sentiment = score > 0 ? "positive" : score < 0 ? "negative" : "neutral";
        return new HelloController.SentimentResult(text, sentiment, score, matched);
    }
}
