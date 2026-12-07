package com.resumescreener.dto;

import java.util.List;

public record MatchResult(
        int overallScore,
        Recommendation recommendation,
        String summary,
        List<String> matchedSkills,
        List<String> missingSkills,
        List<String> strengths,
        List<String> concerns,
        List<String> interviewQuestions
) {
    public enum Recommendation {
        STRONG_MATCH,
        POTENTIAL_MATCH,
        NOT_A_MATCH
    }
}
