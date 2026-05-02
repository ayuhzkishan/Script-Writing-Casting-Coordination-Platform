package com.antigravity.scriptcast.application;

import com.antigravity.scriptcast.BaseIntegrationTest;
import com.antigravity.scriptcast.domain.enums.*;
import com.antigravity.scriptcast.persistence.repository.*;
import com.antigravity.scriptcast.service.application.ApplicationService;
import com.antigravity.scriptcast.service.application.ReCastingFlowService;
import com.antigravity.scriptcast.service.application.dto.ApplicationCreateRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;

import static org.assertj.core.api.Assertions.*;

import java.util.UUID;

class ApplicationServiceTest extends BaseIntegrationTest {

    @Autowired private ApplicationService applicationService;
    @Autowired private ReCastingFlowService reCastingFlowService;
    @Autowired private ApplicationRepository applicationRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private ScriptRepository scriptRepository;
    @Autowired private RoleRepository roleRepository;

    @Test
    @WithMockUser(roles = "ACTOR")
    void duplicateApplication_throwsDuplicateException() {
        var actor = TestDataHelper.createActor(userRepository);
        var role  = TestDataHelper.createOpenRole(userRepository, scriptRepository, roleRepository);

        applicationService.apply(actor.getId(), role.getId(), new ApplicationCreateRequest("First"));

        assertThatThrownBy(() ->
                applicationService.apply(actor.getId(), role.getId(), new ApplicationCreateRequest("Second"))
        ).isInstanceOf(com.antigravity.scriptcast.service.shared.exception.DuplicateApplicationException.class);
    }

    @Test
    @WithMockUser(roles = "ACTOR")
    void withdraw_changesStatusToWithdrawn() {
        var actor = TestDataHelper.createActor(userRepository);
        var role  = TestDataHelper.createOpenRole(userRepository, scriptRepository, roleRepository);

        var app = applicationService.apply(actor.getId(), role.getId(), new ApplicationCreateRequest("Note"));
        assertThat(app.getStatus()).isEqualTo(ApplicationStatus.SUBMITTED);

        applicationService.withdraw(app.getId(), actor.getId());
        var updated = applicationRepository.findById(app.getId()).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(ApplicationStatus.WITHDRAWN);
    }

    @Test
    @WithMockUser(roles = "DIRECTOR")
    void reCasting_reopensRoleAndSetsReopenFlag() {
        var actor    = TestDataHelper.createActor(userRepository);
        var role     = TestDataHelper.createOpenRole(userRepository, scriptRepository, roleRepository);
        var app      = applicationService.apply(actor.getId(), role.getId(), new ApplicationCreateRequest("Note"));

        // Manually set to SELECTED (simulating director selection)
        app.setStatus(ApplicationStatus.SELECTED);
        applicationRepository.save(app);
        role.setStatus(RoleStatus.FILLED);
        roleRepository.save(role);

        reCastingFlowService.triggerReCasting(app.getId(), UUID.randomUUID());

        var updatedApp  = applicationRepository.findById(app.getId()).orElseThrow();
        var updatedRole = roleRepository.findById(role.getId()).orElseThrow();

        assertThat(updatedApp.getStatus()).isEqualTo(ApplicationStatus.WITHDRAWN);
        assertThat(updatedApp.isReopenFlag()).isTrue();
        assertThat(updatedRole.getStatus()).isEqualTo(RoleStatus.OPEN_FOR_APPLICATIONS);
    }
}
