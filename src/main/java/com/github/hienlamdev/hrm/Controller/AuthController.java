package com.github.hienlamdev.hrm.Controller;

import com.github.hienlamdev.hrm.Entity.JwtProvider;
import com.github.hienlamdev.hrm.Entity.JwtResponse;
import com.github.hienlamdev.hrm.Entity.LoginRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final com.github.hienlamdev.hrm.Entity.JwtProvider jwtProvider;

    @PostMapping("/login")
    public ResponseEntity<com.github.hienlamdev.hrm.Entity.JwtResponse> authenticateUser(@RequestBody com.github.hienlamdev.hrm.Entity.LoginRequest loginRequest) {
        // 1. Xác thực username/password thông qua AuthenticationManager
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        // 2. Lưu thông tin xác thực vào Security Context
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 3. Sinh chuỗi JWT Token
        String jwt = jwtProvider.generateToken(authentication);

        // 4. Trả về Response DTO dạng JSON theo đúng yêu cầu
        com.github.hienlamdev.hrm.Entity.JwtResponse response = com.github.hienlamdev.hrm.Entity.JwtResponse.builder()
                .accessToken(jwt)
                .type("Bearer")
                .username(loginRequest.getUsername())
                .build();

        return ResponseEntity.ok(response);
    }
}
