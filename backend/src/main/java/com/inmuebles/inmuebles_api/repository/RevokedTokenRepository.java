package com.inmuebles.inmuebles_api.repository;

import com.inmuebles.inmuebles_api.model.RevokedToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RevokedTokenRepository extends JpaRepository<RevokedToken, UUID> {
    boolean existsByTokenHash(String tokenHash);
}
