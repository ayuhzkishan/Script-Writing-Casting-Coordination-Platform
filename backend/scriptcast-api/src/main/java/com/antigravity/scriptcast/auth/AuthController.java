package com.antigravity.scriptcast.auth;

import com.antigravity.scriptcast.security.UserPrincipal;
import com.antigravity.scriptcast.service.auth.AuthService;
import com.antigravity.scriptcast.service.auth.dto.AuthResponse;
import com.antigravity.scriptcast.service.auth.dto.LoginRequest;
import com.antigravity.scriptcast.service.auth.dto.RegisterRequest;
import com.antigravity.scriptcast.shared.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> register(@RequestBody @Valid RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.status(201).body(ApiResponse.success(null));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody @Valid LoginRequest request) {
        AuthResponse response = authService.login(request);
        ResponseCookie refreshCookie = ResponseCookie.from("refresh_token", response.refreshToken())
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .maxAge(Duration.ofDays(7))
                .path("/api/v1/auth/refresh")
                .build();

        AuthResponse masked = new AuthResponse(
                response.accessToken(), null, response.userId(), response.role(), response.name());

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
                .body(ApiResponse.success(masked));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(
            @CookieValue("refresh_token") String refreshToken) {
        AuthResponse response = authService.refreshToken(refreshToken);
        ResponseCookie newCookie = ResponseCookie.from("refresh_token", response.refreshToken())
                .httpOnly(true).secure(true).sameSite("Strict")
                .maxAge(Duration.ofDays(7)).path("/api/v1/auth/refresh").build();

        AuthResponse masked = new AuthResponse(
                response.accessToken(), null, response.userId(), response.role(), response.name());

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, newCookie.toString())
                .body(ApiResponse.success(masked));
    }

    @DeleteMapping("/session")
    public ResponseEntity<ApiResponse<Void>> logout(@AuthenticationPrincipal UserPrincipal principal) {
        authService.logout(principal.userId());
        ResponseCookie clearCookie = ResponseCookie.from("refresh_token", "")
                .maxAge(0).path("/api/v1/auth/refresh").build();
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, clearCookie.toString())
                .body(ApiResponse.success(null));
    }

    @GetMapping("/verify")
    public ResponseEntity<ApiResponse<Void>> verifyEmail(@RequestParam String token) {
        authService.verifyEmail(token);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
