package com.antigravity.scriptcast.search;

import com.antigravity.scriptcast.actor.ActorProfileResponse;
import com.antigravity.scriptcast.role.RoleResponse;
import com.antigravity.scriptcast.service.search.SearchService;
import com.antigravity.scriptcast.shared.ApiMeta;
import com.antigravity.scriptcast.shared.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping("/roles")
    public ResponseEntity<ApiResponse<List<RoleResponse>>> searchRoles(
            @RequestParam(required = false) String q,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<com.antigravity.scriptcast.domain.entity.Role> page = searchService.searchRoles(q, pageable);
        return ResponseEntity.ok(ApiResponse.success(
                page.getContent().stream().map(RoleResponse::from).toList(),
                new ApiMeta(page.getNumber(), page.getSize(), page.getTotalElements(), null)));
    }

    @GetMapping("/actors")
    public ResponseEntity<ApiResponse<List<ActorProfileResponse>>> searchActors(
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge,
            @RequestParam(required = false) String skill,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<com.antigravity.scriptcast.domain.entity.ActorProfile> page =
                searchService.searchActors(location, minAge, maxAge, skill, pageable);
        return ResponseEntity.ok(ApiResponse.success(
                page.getContent().stream().map(ActorProfileResponse::from).toList(),
                new ApiMeta(page.getNumber(), page.getSize(), page.getTotalElements(), null)));
    }
}
