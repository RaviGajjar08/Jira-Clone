package com.jira.jiraclone.security;

import com.jira.jiraclone.entity.AuthProvider;
import com.jira.jiraclone.entity.Role;
import com.jira.jiraclone.entity.User;
import com.jira.jiraclone.entity.UserStatus;
import com.jira.jiraclone.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService
        implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public OAuth2User loadUser(
            OAuth2UserRequest userRequest
    ) throws OAuth2AuthenticationException {

        OAuth2User oauthUser =
                new DefaultOAuth2UserService()
                        .loadUser(userRequest);

        String registrationId =
                userRequest.getClientRegistration()
                        .getRegistrationId();

        Map<String, Object> attributes =
                oauthUser.getAttributes();

        System.out.println("=================================");
        System.out.println("PROVIDER = " + registrationId);
        System.out.println("ATTRIBUTES = " + attributes);
        System.out.println("=================================");

        String email = null;
        String name = null;
        String providerId = null;

        // GOOGLE
        if ("google".equals(registrationId)) {
            email = (String) attributes.get("email");
            name = (String) attributes.get("name");
            providerId = (String) attributes.get("sub");
        }

        // GITHUB
        else if ("github".equals(registrationId)) {
            email = (String) attributes.get("email");
            name = (String) attributes.get("name");
            providerId = String.valueOf(attributes.get("id"));

            if (name == null) {
                name = (String) attributes.get("login");
            }

            if (email == null) {
                String login = (String) attributes.get("login");
                email = login + "@github.local";
            }
        }

        System.out.println("EMAIL = " + email);
        System.out.println("NAME = " + name);
        System.out.println("PROVIDER ID = " + providerId);

        if (email == null) {
            System.out.println("ERROR: email is null, cannot save user!");
            return oauthUser;
        }

        Optional<User> existingUser =
                userRepository.findByEmailAndDeletedFalse(email);

        User user;

        if (existingUser.isPresent()) {
            user = existingUser.get();
            user.setProvider(
                    AuthProvider.valueOf(registrationId.toUpperCase())
            );
            user.setProviderId(providerId);
            user.setLastLoginAt(LocalDateTime.now());
            System.out.println("EXISTING USER UPDATED: " + email);
        } else {
            user = User.builder()
                    .name(name)
                    .email(email)
                    .provider(
                            AuthProvider.valueOf(
                                    registrationId.toUpperCase()
                            )
                    )
                    .providerId(providerId)
                    .role(Role.USER)
                    .status(UserStatus.ONLINE)
                    .enabled(true)
                    .deleted(false)
                    .lastLoginAt(LocalDateTime.now())
                    .lastActivityAt(LocalDateTime.now())
                    .build();;
            System.out.println("NEW USER CREATED: " + email);
        }

        User savedUser = userRepository.save(user);
        System.out.println("USER SAVED SUCCESSFULLY with ID: " + savedUser.getId());

        return oauthUser;
    }
}