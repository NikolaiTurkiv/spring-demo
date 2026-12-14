package ru.example.demo;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sentiment")
public class HelloController {
    private final SentimentAnalyzer analyzer;

    public HelloController(SentimentAnalyzer analyzer) {
        this.analyzer = analyzer;
    }

    @GetMapping
    public SentimentResult analyzeQuery(@RequestParam String text) {
        return analyzer.analyze(text);
    }

    @PostMapping
    public SentimentResult analyzeBody(@RequestBody Map<String, String> body) {
        return analyzer.analyze(body.get("text"));
    }

    public record SentimentResult(String text, String sentiment, int score, int matchedTokens) {}
}
