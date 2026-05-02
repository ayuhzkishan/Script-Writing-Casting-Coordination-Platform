package com.antigravity.scriptcast.application;

import com.antigravity.scriptcast.domain.entity.*;
import com.antigravity.scriptcast.domain.enums.*;
import com.antigravity.scriptcast.persistence.repository.*;

/** Shared factory helpers for integration tests. */
public class TestDataHelper {

    public static User createActor(UserRepository repo) {
        User u = new User("actor-" + java.util.UUID.randomUUID() + "@test.com",
                "$2a$12$hash", "Test Actor", UserRole.ACTOR);
        u.setStatus(AccountStatus.ACTIVE);
        return repo.save(u);
    }

    public static com.antigravity.scriptcast.domain.entity.Role createOpenRole(
            UserRepository userRepo,
            ScriptRepository scriptRepo,
            RoleRepository roleRepo) {
        User writer = new User("writer-" + java.util.UUID.randomUUID() + "@test.com",
                "$2a$12$hash", "Writer", UserRole.WRITER);
        writer.setStatus(AccountStatus.ACTIVE);
        writer = userRepo.save(writer);

        Script script = new Script("Test Script " + java.util.UUID.randomUUID(), "Content", writer);
        script = scriptRepo.save(script);

        com.antigravity.scriptcast.domain.entity.Role role =
                new com.antigravity.scriptcast.domain.entity.Role(script, "Lead Role", "Description");
        role.setStatus(RoleStatus.OPEN_FOR_APPLICATIONS);
        role.setVisibility(RoleVisibility.PUBLIC);
        return roleRepo.save(role);
    }
}
