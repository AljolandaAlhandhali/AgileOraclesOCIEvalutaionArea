package com.agileoracles.leave_portal_app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @GetMapping("/user")
    public ResponseEntity<Map<String, Object>> getCurrentUser(
            @AuthenticationPrincipal OAuth2User oauth2User
    ) {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put(
                "name",
                oauth2User.getAttribute("name")
        );

        response.put(
                "email",
                oauth2User.getAttribute("email")
        );

        response.put(
                "authenticated",
                true
        );

        return ResponseEntity.ok(response);
    }
}