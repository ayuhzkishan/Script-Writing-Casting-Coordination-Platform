package com.antigravity.scriptcast.service.search;

import com.antigravity.scriptcast.domain.entity.ActorProfile;
import com.antigravity.scriptcast.domain.entity.Role;
import com.antigravity.scriptcast.domain.enums.RoleStatus;
import com.antigravity.scriptcast.domain.enums.RoleVisibility;
import com.antigravity.scriptcast.persistence.repository.ActorProfileRepository;
import com.antigravity.scriptcast.persistence.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SearchService {

    private final RoleRepository roleRepository;
    private final ActorProfileRepository actorProfileRepository;

    /**
     * Searches public open roles by partial name match.
     * Cacheable for 5 minutes since this is a high-traffic read endpoint.
     */
    @Transactional(readOnly = true)
    @Cacheable(value = "search:roles", key = "#query + ':' + #pageable.pageNumber")
    public Page<Role> searchRoles(String query, Pageable pageable) {
        if (query == null || query.isBlank()) {
            return roleRepository.findPublicOpenRoles(pageable);
        }
        return roleRepository.searchByName(query.toLowerCase().trim(), pageable);
    }

    /**
     * Searches actor profiles. Restricted to Directors and Coordinators.
     */
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('DIRECTOR', 'CASTING_COORDINATOR', 'ADMIN')")
    public Page<ActorProfile> searchActors(String location, Integer minAge, Integer maxAge,
                                           String skill, Pageable pageable) {
        if (skill != null && !skill.isBlank()) {
            List<ActorProfile> bySkill = actorProfileRepository.findBySkill(skill);
            // Filter by other criteria if provided
            List<ActorProfile> filtered = bySkill.stream()
                    .filter(p -> location == null || (p.getLocation() != null
                            && p.getLocation().toLowerCase().contains(location.toLowerCase())))
                    .toList();
            // Manual pagination
            int start = (int) pageable.getOffset();
            int end = Math.min(start + pageable.getPageSize(), filtered.size());
            List<ActorProfile> page = start > filtered.size() ? List.of() : filtered.subList(start, end);
            return new PageImpl<>(page, pageable, filtered.size());
        }
        return actorProfileRepository.searchActors(location, minAge, maxAge, pageable);
    }
}
