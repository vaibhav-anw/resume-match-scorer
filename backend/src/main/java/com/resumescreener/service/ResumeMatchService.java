package com.resumescreener.service;

import com.resumescreener.config.AppProperties;
import com.resumescreener.dto.MatchResult;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ResumeMatchService {

    private final ResumeTextExtractor textExtractor;
    private final GeminiResumeMatcher matcher;
    private final AppProperties properties;

    public ResumeMatchService(ResumeTextExtractor textExtractor, GeminiResumeMatcher matcher, AppProperties properties) {
        this.textExtractor = textExtractor;
        this.matcher = matcher;
        this.properties = properties;
    }

    public MatchResult analyse(MultipartFile resume, String jobDescription) {
        if (!StringUtils.hasText(jobDescription)) {
            throw new IllegalArgumentException("A job description is required.");
        }
        String resumeText = cap(textExtractor.extract(resume));
        String jobText = cap(jobDescription.trim());
        return matcher.match(resumeText, jobText);
    }

    private String cap(String value) {
        int maxCharacters = properties.resume().maxCharacters();
        if (value.length() <= maxCharacters) {
            return value;
        }
        int tailLength = Math.min(5_000, maxCharacters / 3);
        int headLength = maxCharacters - tailLength;
        return value.substring(0, headLength)
                + "\n\n[Content shortened for analysis]\n\n"
                + value.substring(value.length() - tailLength);
    }
}
