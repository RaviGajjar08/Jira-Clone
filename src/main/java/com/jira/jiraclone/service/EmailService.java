package com.jira.jiraclone.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    /*
     * =========================================================
     * PASSWORD RESET OTP
     * =========================================================
     */

    public void sendPasswordResetOtp(
            String email,
            String otp
    ) {

        SimpleMailMessage message =
                new SimpleMailMessage();

        message.setTo(email);

        message.setSubject(
                "Password Reset OTP"
        );

        message.setText(
                "Your password reset OTP is: "
                        + otp
                        + "\n\nValid for 10 minutes."
        );

        mailSender.send(message);
    }

    /*
     * =========================================================
     * WORKSPACE INVITATION
     * =========================================================
     */

    public void sendWorkspaceInvitationEmail(
            String email,
            String workspaceName,
            String invitationToken
    ) {

        String baseUrl =
                frontendUrl.endsWith("/")
                        ? frontendUrl.substring(
                        0,
                        frontendUrl.length() - 1
                )
                        : frontendUrl;

        String invitationLink =
                baseUrl
                        + "/app/workspace-invitations/"
                        + invitationToken;

        SimpleMailMessage message =
                new SimpleMailMessage();

        message.setTo(email);

        message.setSubject(
                "Invitation to join "
                        + workspaceName
        );

        message.setText(
                "You have been invited to join the workspace: "
                        + workspaceName
                        + "\n\n"
                        + "Accept or decline your invitation using the link below:"
                        + "\n\n"
                        + invitationLink
                        + "\n\n"
                        + "This invitation expires in 24 hours."
        );

        mailSender.send(message);
    }
}