package com.jira.jiraclone.service;

import com.jira.jiraclone.entity.User;
import com.jira.jiraclone.entity.UserStatus;
import com.jira.jiraclone.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserStatusScheduler {

    private final UserRepository userRepository;

    @Scheduled(fixedRate = 300000) // Every 5 minutes
    public void updateUserStatus() {

        List<User> users =
                userRepository.findByEnabledTrueAndDeletedFalse();

        LocalDateTime now = LocalDateTime.now();

        for (User user : users) {

            if (user.getLastActivityAt() == null) {
                continue;
            }

            long minutes =
                    java.time.Duration
                            .between(
                                    user.getLastActivityAt(),
                                    now
                            )
                            .toMinutes();

            if (minutes >= 60) {

                user.setStatus(UserStatus.OFFLINE);

            } else if (minutes >= 15) {

                user.setStatus(UserStatus.AWAY);

            }

            userRepository.save(user);
        }
    }
}