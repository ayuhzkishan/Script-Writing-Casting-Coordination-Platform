package com.antigravity.scriptcast.script;

import com.antigravity.scriptcast.security.UserPrincipal;
import com.antigravity.scriptcast.service.script.ScriptPdfExportService;
import com.antigravity.scriptcast.service.script.ScriptService;
import com.antigravity.scriptcast.service.script.dto.ScriptCreateRequest;
import com.antigravity.scriptcast.service.script.dto.ScriptUpdateRequest;
import com.antigravity.scriptcast.shared.ApiMeta;
import com.antigravity.scriptcast.shared.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/scripts")
@RequiredArgsConstructor
public class ScriptController {

    private final ScriptService scriptService;
    private final ScriptPdfExportService pdfExportService;

    @PostMapping
    public ResponseEntity<ApiResponse<ScriptResponse>> createScript(
            @RequestBody @Valid ScriptCreateRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        var script = scriptService.createScript(principal.userId(), request);
        return ResponseEntity.status(201).body(ApiResponse.success(ScriptResponse.from(script)));
    }

    @GetMapping("/{scriptId}")
    public ResponseEntity<ApiResponse<ScriptResponse>> getScript(
            @PathVariable UUID scriptId,
            @AuthenticationPrincipal UserPrincipal principal) {
        var script = scriptService.getScript(scriptId, principal.userId());
        return ResponseEntity.ok(ApiResponse.success(ScriptResponse.from(script)));
    }

    @PatchMapping("/{scriptId}")
    public ResponseEntity<ApiResponse<ScriptResponse>> updateScript(
            @PathVariable UUID scriptId,
            @RequestBody ScriptUpdateRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        var script = scriptService.updateScript(scriptId, principal.userId(), request);
        return ResponseEntity.ok(ApiResponse.success(ScriptResponse.from(script)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Object>> listMyScripts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal UserPrincipal principal) {
        Page<?> scripts = scriptService.getUserScripts(
                principal.userId(), PageRequest.of(page, size, Sort.by("updatedAt").descending()));
        ApiMeta meta = new ApiMeta(page, size, scripts.getTotalElements(), null);
        return ResponseEntity.ok(ApiResponse.success(scripts.getContent(), meta));
    }

    @PostMapping("/{scriptId}/revert/{versionNumber}")
    public ResponseEntity<ApiResponse<Void>> revertToVersion(
            @PathVariable UUID scriptId,
            @PathVariable Integer versionNumber,
            @AuthenticationPrincipal UserPrincipal principal) {
        scriptService.revertToVersion(scriptId, versionNumber, principal.userId());
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    // ── PDF Export ────────────────────────────────────────────────────────────

    @GetMapping("/{scriptId}/export/pdf")
    public ResponseEntity<byte[]> exportPdf(
            @PathVariable UUID scriptId,
            @AuthenticationPrincipal UserPrincipal principal) {
        byte[] pdf = pdfExportService.exportToPdf(scriptId, principal.userId());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"script-" + scriptId + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
