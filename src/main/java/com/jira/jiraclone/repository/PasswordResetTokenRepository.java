package com.jira.jiraclone.repository;

import com.jira.jiraclone.entity.PasswordResetToken;
import com.jira.jiraclone.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Modifying;

import java.time.LocalDateTime;
import java.util.Optional;

public interface PasswordResetTokenRepository
        extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByOtp(String otp);

    Optional<PasswordResetToken> findByUser(
            User user
    );

    @Modifying
    @Transactional
    @Query("""
DELETE FROM PasswordResetToken t
WHERE t.expiryDate < :now
""")
    void deleteAllExpiredTokens(
            @Param("now")
            LocalDateTime now
    );
}