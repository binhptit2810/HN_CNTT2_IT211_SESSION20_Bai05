package com.attraction.service;

import com.attraction.dto.LoginRequest;
import com.attraction.dto.LoginResponse;
import com.attraction.dto.RefreshTokenRequest;
import com.attraction.entity.AuthSession;
import com.attraction.entity.FanAccount;
import com.attraction.repository.AuthSessionRepository;
import com.attraction.repository.FanAccountRepository;
import com.attraction.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final FanAccountRepository fanAccountRepository;
    private final AuthSessionRepository authSessionRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        FanAccount fanAccount = fanAccountRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<String> roles = List.of(fanAccount.getRole().name());

        String accessToken = jwtUtil.generateAccessToken(fanAccount.getId(), fanAccount.getEmail(), roles);
        String refreshToken = jwtUtil.generateRefreshToken(fanAccount.getId(), fanAccount.getEmail());

        AuthSession authSession = new AuthSession();
        authSession.setRefreshTokenValue(refreshToken);
        authSession.setIsRevoked(false);
        authSession.setIsExpired(false);
        authSession.setFanId(fanAccount.getId());
        authSessionRepository.save(authSession);

        return new LoginResponse(accessToken, refreshToken, fanAccount.getEmail(), fanAccount.getRole().name());
    }

    public LoginResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();
        String email = jwtUtil.extractEmail(refreshToken);

        Optional<AuthSession> authSessionOpt = authSessionRepository.findByRefreshTokenValue(refreshToken);
        if (authSessionOpt.isEmpty()) {
            throw new RuntimeException("Invalid refresh token");
        }

        AuthSession authSession = authSessionOpt.get();
        if (authSession.getIsRevoked() || authSession.getIsExpired()) {
            throw new RuntimeException("Refresh token has been revoked or expired");
        }

        FanAccount fanAccount = fanAccountRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<String> roles = List.of(fanAccount.getRole().name());
        String newAccessToken = jwtUtil.generateAccessToken(fanAccount.getId(), fanAccount.getEmail(), roles);

        return new LoginResponse(newAccessToken, refreshToken, fanAccount.getEmail(), fanAccount.getRole().name());
    }

    public void logout() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            FanAccount fanAccount = fanAccountRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            List<AuthSession> activeSessions = authSessionRepository.findByFanIdAndIsRevokedFalse(fanAccount.getId());
            
            activeSessions.stream()
                    .forEach(session -> {
                        session.setIsRevoked(true);
                        authSessionRepository.save(session);
                    });

            SecurityContextHolder.clearContext();
        }
    }
}
