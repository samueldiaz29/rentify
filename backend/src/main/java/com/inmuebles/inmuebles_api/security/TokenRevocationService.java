package com.inmuebles.inmuebles_api.security;

import com.inmuebles.inmuebles_api.model.RevokedToken;
import com.inmuebles.inmuebles_api.repository.RevokedTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TokenRevocationService {
    private final RevokedTokenRepository revokedTokenRepository;
    private final JwtService jwtService;

    @Transactional
    public void revokeToken(String token) {
        String tokenHash = jwtService.hashToken(token);
        if (revokedTokenRepository.existsByTokenHash(tokenHash)) {
            return;
        }

        RevokedToken revokedToken = RevokedToken.builder()
                .tokenHash(tokenHash)
                .expiresAt(jwtService.extractExpirationDate(token))
                .build();

        revokedTokenRepository.save(revokedToken);
    }

    @Transactional(readOnly = true)
    public boolean isRevoked(String token) {
        String tokenHash = jwtService.hashToken(token);
        return revokedTokenRepository.existsByTokenHash(tokenHash);
    }
}