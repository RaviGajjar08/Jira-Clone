package com.jira.jiraclone.security;

import com.jira.jiraclone.entity.User;
import com.jira.jiraclone.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class UserActivityFilter extends OncePerRequestFilter {

    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null
                && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName())) {

            String email = authentication.getName();

            userRepository.findByEmailAndDeletedFalse(email)
                    .ifPresent(user -> {
                        user.setLastActivityAt(LocalDateTime.now());
                        if (user.getLastActivityAt() == null
                                || user.getLastActivityAt()
                                .isBefore(LocalDateTime.now().minusMinutes(1))) {

                            user.setLastActivityAt(LocalDateTime.now());
                            userRepository.save(user);
                        }
                    });
        }

        filterChain.doFilter(request, response);
    }
}
