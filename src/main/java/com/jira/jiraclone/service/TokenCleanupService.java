package com.jira.jiraclone.service;

import com.jira.jiraclone.repository.PasswordResetTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TokenCleanupService {

    private final PasswordResetTokenRepository repository;

    @Scheduled(cron = "0 0 * * * *")
    public void deleteExpiredTokens() {

        repository.deleteAllExpiredTokens(
                LocalDateTime.now()
        );
    }
}
