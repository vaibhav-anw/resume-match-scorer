package com.resumescreener.controller;

import com.resumescreener.dto.MatchResult;
import com.resumescreener.service.ResumeMatchService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/matches")
@Validated
public class MatchController {

    private final ResumeMatchService matchService;

    public MatchController(ResumeMatchService matchService) {
        this.matchService = matchService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public MatchResult createMatch(
            @RequestPart("resume") MultipartFile resume,
            @RequestParam @NotBlank(message = "A job description is required.") @Size(max = 30_000, message = "Job description must be 30,000 characters or fewer.") String jobDescription
    ) {
        return matchService.analyse(resume, jobDescription);
    }
}
