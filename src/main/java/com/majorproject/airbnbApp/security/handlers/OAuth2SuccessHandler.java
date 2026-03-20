package com.majorproject.airbnbApp.security.handlers;

import com.majorproject.airbnbApp.entities.User;
import com.majorproject.airbnbApp.entities.enums.Role;
import com.majorproject.airbnbApp.notification.EmailService;
import com.majorproject.airbnbApp.security.JWT_Service;
import com.majorproject.airbnbApp.services.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserService  userService;
    private final JWT_Service  jwtServices;
    private final EmailService emailService; // ← NEW

    @Value("${deploy.env}")
    private String deployenv;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication)
            throws IOException, ServletException {

        OAuth2AuthenticationToken token     = (OAuth2AuthenticationToken) authentication;
        DefaultOAuth2User         oAuth2User = (DefaultOAuth2User) token.getPrincipal();

        String email = oAuth2User.getAttribute("email");
        String name  = oAuth2User.getAttribute("name");

        log.info("[OAuth2] Login attempt for email: {}", email);

        User    user  = userService.findByEmail(email);
        boolean isNew = (user == null);

        if (isNew) {
            log.info("[OAuth2] New user via Google — creating account for {}", email);

            user = User.builder()
                    .name(name)
                    .email(email)
                    .password(null)
                    .active(true)
                    .roles(Set.of(Role.GUEST))
                    .build();

            user = userService.save(user);
            log.info("[OAuth2] Created new user with id: {}", user.getId());

            // ✅ Send welcome email only for brand-new Google users
            emailService.sendWelcomeEmail(user);

        } else {
            log.info("[OAuth2] Existing user found with id: {}", user.getId());
        }

        // ── Generate tokens ──────────────────────────────────────────────────
        String accessToken  = jwtServices.generateAccessToken(user);
        String refreshToken = jwtServices.generateRefreshToken(user);

        // ── Set refresh token as httpOnly cookie ─────────────────────────────
        Cookie cookie = new Cookie("refreshToken", refreshToken);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(7 * 24 * 60 * 60); // 7 days
        cookie.setSecure("production".equals(deployenv));
        response.addCookie(cookie);

        // ── Redirect to frontend callback page ───────────────────────────────
        String frontEndUrl = "http://localhost:8080/oauth-callback?token=" + accessToken;
        log.info("[OAuth2] Redirecting to frontend: {}", frontEndUrl);
        response.sendRedirect(frontEndUrl);
    }
}