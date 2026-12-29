package com.jira.jiraclone.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler
        implements AuthenticationSuccessHandler {

    private final JwtUtil jwtUtil;

    @Value("${app.oauth.redirect-uri}")
    private String redirectUri;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {

        OAuth2User oauthUser =
                (OAuth2User) authentication.getPrincipal();

        // DEBUG: print all attributes to verify what provider returns
        System.out.println("=================================");
        System.out.println("OAUTH2 ATTRIBUTES = " + oauthUser.getAttributes());

        String email = oauthUser.getAttribute("email");

        // Fallback for GitHub private email (stored as login@github.local)
        if (email == null) {
            email = oauthUser.getAttribute("preferred_username");
        }

        // Final fallback: build github.local email same way as CustomOAuth2UserService
        if (email == null) {
            String login = oauthUser.getAttribute("login");
            if (login != null) {
                email = login + "@github.local";
            }
        }

        System.out.println("EMAIL FOR JWT = " + email);
        System.out.println("=================================");

        if (email == null) {
            // Cannot generate token without email — redirect with error
            response.sendRedirect(redirectUri + "?error=email_not_found");
            return;
        }

        String jwt = jwtUtil.generateToken(email);

        System.out.println("JWT = " + jwt);

        String targetUrl = redirectUri + "?token=" + jwt;

        response.sendRedirect(targetUrl);
    }
}