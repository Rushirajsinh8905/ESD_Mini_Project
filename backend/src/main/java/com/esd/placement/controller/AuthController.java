package com.esd.placement.controller;

import com.esd.placement.dto.CurrentUserResponse;
import com.esd.placement.security.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @GetMapping("/me")
    public CurrentUserResponse currentUser(@AuthenticationPrincipal OidcUser user) {
        String role = user.getAuthorities().stream().map(GrantedAuthority::getAuthority)
                .filter(value -> value.startsWith("ROLE_")).map(value -> value.substring("ROLE_".length()))
                .findFirst().orElse(Role.USER.name());
        return new CurrentUserResponse(user.getEmail(), user.getFullName(), role);
    }
}
