package com.antigravity.scriptcast.service.shared;

import com.antigravity.scriptcast.domain.enums.ApplicationStatus;
import com.antigravity.scriptcast.domain.enums.AuditionStatus;
import com.antigravity.scriptcast.domain.enums.FeedbackStatus;
import com.antigravity.scriptcast.domain.enums.RoleStatus;
import com.antigravity.scriptcast.domain.enums.ScriptStatus;
import com.antigravity.scriptcast.service.shared.exception.InvalidStateTransitionException;

import java.util.Map;
import java.util.Set;

public final class StateMachineValidator {

    private static final Map<Enum<?>, Set<Enum<?>>> VALID_TRANSITIONS = Map.of(
        ScriptStatus.DRAFT,                    Set.of(ScriptStatus.UNDER_REVIEW),
        ScriptStatus.UNDER_REVIEW,             Set.of(ScriptStatus.PUBLISHED, ScriptStatus.REVISED),
        ScriptStatus.REVISED,                  Set.of(ScriptStatus.UNDER_REVIEW),
        ScriptStatus.PUBLISHED,                Set.of(ScriptStatus.ARCHIVED)
    );

    private static final Map<Enum<?>, Set<Enum<?>>> APP_TRANSITIONS = Map.of(
        ApplicationStatus.SUBMITTED,           Set.of(ApplicationStatus.UNDER_REVIEW, ApplicationStatus.WITHDRAWN),
        ApplicationStatus.UNDER_REVIEW,        Set.of(ApplicationStatus.SHORTLISTED, ApplicationStatus.REJECTED),
        ApplicationStatus.SHORTLISTED,         Set.of(ApplicationStatus.AUDITION_SCHEDULED, ApplicationStatus.REJECTED),
        ApplicationStatus.AUDITION_SCHEDULED,  Set.of(ApplicationStatus.AUDITION_ATTENDED, ApplicationStatus.WITHDRAWN),
        ApplicationStatus.AUDITION_ATTENDED,   Set.of(ApplicationStatus.SELECTED, ApplicationStatus.NOT_SELECTED)
    );

    private static final Map<Enum<?>, Set<Enum<?>>> ROLE_TRANSITIONS = Map.of(
        RoleStatus.UNDEFINED,              Set.of(RoleStatus.DEFINED, RoleStatus.CANCELLED),
        RoleStatus.DEFINED,                Set.of(RoleStatus.OPEN_FOR_APPLICATIONS, RoleStatus.CANCELLED),
        RoleStatus.OPEN_FOR_APPLICATIONS,  Set.of(RoleStatus.CLOSED, RoleStatus.FILLED, RoleStatus.CANCELLED),
        RoleStatus.CLOSED,                 Set.of(RoleStatus.OPEN_FOR_APPLICATIONS, RoleStatus.FILLED, RoleStatus.CANCELLED)
    );

    private static final Map<Enum<?>, Set<Enum<?>>> AUDITION_TRANSITIONS = Map.of(
        AuditionStatus.UNSCHEDULED,  Set.of(AuditionStatus.SCHEDULED, AuditionStatus.CANCELLED),
        AuditionStatus.SCHEDULED,    Set.of(AuditionStatus.IN_PROGRESS, AuditionStatus.CANCELLED, AuditionStatus.NO_SHOW),
        AuditionStatus.IN_PROGRESS,  Set.of(AuditionStatus.COMPLETED, AuditionStatus.CANCELLED, AuditionStatus.NO_SHOW)
    );


    private static final Map<Enum<?>, Set<Enum<?>>> FEEDBACK_TRANSITIONS = Map.of(
        FeedbackStatus.PENDING,     Set.of(FeedbackStatus.DRAFT),
        FeedbackStatus.DRAFT,       Set.of(FeedbackStatus.SUBMITTED),
        FeedbackStatus.SUBMITTED,   Set.of(FeedbackStatus.VALIDATED, FeedbackStatus.DISPUTED),
        FeedbackStatus.VALIDATED,   Set.of(FeedbackStatus.PUBLISHED, FeedbackStatus.DISPUTED)
    );

    private StateMachineValidator() {}

    @SuppressWarnings("unchecked")
    public static <T extends Enum<T>> void assertValidTransition(T from, T to) {
        Map<Enum<?>, Set<Enum<?>>> map = resolveMap(from);
        Set<Enum<?>> valid = map.getOrDefault(from, Set.of());
        if (!valid.contains(to)) {
            throw new InvalidStateTransitionException(
                    String.format("Cannot transition %s from '%s' to '%s'",
                            from.getClass().getSimpleName(), from, to));
        }
    }

    private static Map<Enum<?>, Set<Enum<?>>> resolveMap(Enum<?> state) {
        if (state instanceof ScriptStatus) return VALID_TRANSITIONS;
        if (state instanceof ApplicationStatus) return APP_TRANSITIONS;
        if (state instanceof RoleStatus) return ROLE_TRANSITIONS;
        if (state instanceof AuditionStatus) return AUDITION_TRANSITIONS;
        if (state instanceof FeedbackStatus) return FEEDBACK_TRANSITIONS;
        throw new IllegalArgumentException("No state machine configured for: " + state.getClass());
    }
}
