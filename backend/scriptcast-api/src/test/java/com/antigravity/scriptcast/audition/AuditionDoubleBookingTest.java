package com.antigravity.scriptcast.audition;

import com.antigravity.scriptcast.BaseIntegrationTest;
import com.antigravity.scriptcast.domain.entity.*;
import com.antigravity.scriptcast.domain.enums.*;
import com.antigravity.scriptcast.persistence.repository.*;
import com.antigravity.scriptcast.service.audition.AuditionService;
import com.antigravity.scriptcast.service.audition.dto.AuditionAssignRequest;
import com.antigravity.scriptcast.service.audition.dto.SlotCreateRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration test verifying SERIALIZABLE isolation prevents double-booking.
 * Two concurrent threads try to assign the same actor to the same slot.
 */
class AuditionDoubleBookingTest extends BaseIntegrationTest {

    @Autowired private AuditionService auditionService;
    @Autowired private AuditionSlotRepository slotRepository;
    @Autowired private ApplicationRepository applicationRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private ScriptRepository scriptRepository;

    private UUID coordinatorId;
    private UUID slotId;
    private UUID applicationId1;
    private UUID applicationId2;

    @BeforeEach
    void setUp() {
        // Coordinator
        User coordinator = new User("coord@test.com", "hash", "Coordinator", UserRole.CASTING_COORDINATOR);
        coordinator.setStatus(AccountStatus.ACTIVE);
        coordinator = userRepository.save(coordinator);
        coordinatorId = coordinator.getId();

        // Slot with maxActors = 1
        AuditionSlot slot = new AuditionSlot();
        slot.setCoordinator(coordinator);
        slot.setDate(LocalDate.now().plusDays(7));
        slot.setTime(LocalTime.of(10, 0));
        slot.setDurationMinutes(30);
        slot.setMaxActors(1);
        slot.setStatus(SlotStatus.OPEN);
        slot = slotRepository.save(slot);
        slotId = slot.getId();

        // Two actors + two applications on same role
        User actor1 = userRepository.save(new User("a1@t.com", "h", "Actor1", UserRole.ACTOR));
        User actor2 = userRepository.save(new User("a2@t.com", "h", "Actor2", UserRole.ACTOR));
        actor1.setStatus(AccountStatus.ACTIVE);
        actor2.setStatus(AccountStatus.ACTIVE);
        userRepository.save(actor1);
        userRepository.save(actor2);

        User writer = userRepository.save(new User("w@t.com", "h", "Writer", UserRole.WRITER));
        writer.setStatus(AccountStatus.ACTIVE);
        userRepository.save(writer);

        Script script = new Script("Test Script", "Content", writer);
        script = scriptRepository.save(script);

        Role role = new Role(script, "Lead", "Description");
        role.setStatus(RoleStatus.OPEN_FOR_APPLICATIONS);
        role = roleRepository.save(role);

        Application app1 = new Application(actor1, role, "Cover 1");
        app1.setStatus(ApplicationStatus.SHORTLISTED);
        applicationId1 = applicationRepository.save(app1).getId();

        Application app2 = new Application(actor2, role, "Cover 2");
        app2.setStatus(ApplicationStatus.SHORTLISTED);
        applicationId2 = applicationRepository.save(app2).getId();
    }

    @Test
    @WithMockUser(roles = "CASTING_COORDINATOR")
    void concurrentSlotAssignment_onlyOneSucceeds() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch latch = new CountDownLatch(2);
        CopyOnWriteArrayList<Exception> errors = new CopyOnWriteArrayList<>();
        CopyOnWriteArrayList<Audition> successes = new CopyOnWriteArrayList<>();

        Runnable task1 = () -> {
            latch.countDown();
            try {
                latch.await();
                Audition a = auditionService.assignActorToSlot(coordinatorId,
                        new AuditionAssignRequest(applicationId1, slotId));
                successes.add(a);
            } catch (Exception e) { errors.add(e); }
        };

        Runnable task2 = () -> {
            latch.countDown();
            try {
                latch.await();
                Audition a = auditionService.assignActorToSlot(coordinatorId,
                        new AuditionAssignRequest(applicationId2, slotId));
                successes.add(a);
            } catch (Exception e) { errors.add(e); }
        };

        executor.submit(task1);
        executor.submit(task2);
        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);

        // Exactly one succeeds, one fails with conflict
        assertThat(successes.size()).isEqualTo(1);
        assertThat(errors.size()).isEqualTo(1);
    }
}
