package com.antigravity.scriptcast.auth;

import com.antigravity.scriptcast.service.auth.PasswordResetService;
import com.antigravity.scriptcast.shared.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    public record PasswordResetRequest(@Email @NotBlank String email) {}
    public record PasswordResetConfirmRequest(
            @NotBlank String token,
            @NotBlank @Size(min = 8, max = 100) String newPassword
    ) {}

    @PostMapping("/password-reset/request")
    public ResponseEntity<ApiResponse<Void>> requestReset(
            @RequestBody @Valid PasswordResetRequest body) {
        passwordResetService.requestReset(body.email());
        // Always 200 — never reveal whether email exists
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PostMapping("/password-reset/confirm")
    public ResponseEntity<ApiResponse<Void>> confirmReset(
            @RequestBody @Valid PasswordResetConfirmRequest body) {
        passwordResetService.confirmReset(body.token(), body.newPassword());
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
