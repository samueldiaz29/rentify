package com.inmuebles.inmuebles_api.security;

import com.inmuebles.inmuebles_api.model.User;
import com.inmuebles.inmuebles_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CurrentUserProvider {
    private final UserRepository userRepository;

    public CustomUserDetails getPrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails principal)) {
            throw new AccessDeniedException("Se requiere una sesión autenticada");
        }
        return principal;
    }

    public UUID getOwnerId() {
        return getPrincipal().getId();
    }

    public User getOwner() {
        return userRepository.getReferenceById(getOwnerId());
    }
}
