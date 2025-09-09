package org.bisag.JKRevenue.utils;

import jakarta.persistence.*;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.UserHistory;
import org.bisag.JKRevenue.models.enums.ActionType;
import org.bisag.JKRevenue.repository.UserHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class UserEntityListener {

    private static UserHistoryRepository userHistoryRepository;

    @Autowired
    public void init(UserHistoryRepository repository) {
        UserEntityListener.userHistoryRepository = repository;
    }

    // ThreadLocal to hold the snapshot of the old state
    private static final ThreadLocal<User> oldState = new ThreadLocal<>();

    // Capture the state before the update happens
    @PreUpdate
    public void beforeUpdate(User user) {
        // Only store state if the user ID is not null (indicating a pre-existing
        // record)
        if (user.getId() != null) {
            // Make sure to capture the state only before the update
            oldState.set(user); // Store a reference to the current state
        }
    }

    @PostUpdate
    public void afterUpdate(User user) {
        User previous = oldState.get(); // Get the previous state before the update
        if (previous != null) {
            // Compare old state with the updated state
            ActionType action = determineAction(user, previous);
            saveUserHistory(user, action, user.getUpdaterId());
        }
        oldState.remove(); // Clean up the snapshot after update
    }

    @PostPersist
    public void afterCreate(User user) {
        saveUserHistory(user, ActionType.CREATED, user.getCreatorId());
    }

    @PostRemove
    public void afterDelete(User user) {
        saveUserHistory(user, ActionType.DELETED, user.getUpdaterId());
    }

    private ActionType determineAction(User updated, User previous) {
        // Compare fields to identify what action to take
        if (!Objects.equals(updated.getPassword(), previous.getPassword())) {
            return ActionType.PASSWORD_CHANGED;
        }

        if (Boolean.TRUE.equals(previous.getIsactive()) && Boolean.FALSE.equals(updated.getIsactive())) {
            return ActionType.INACTIVE;
        }

        if (!Objects.equals(updated.getDistrictId(), previous.getDistrictId()) ||
                !Objects.equals(updated.getTehsilId(), previous.getTehsilId())) {
            return ActionType.TRANSFERRED;
        }

        // Default to UPDATED if no other action matches
        return ActionType.UPDATED;
    }

    private void saveUserHistory(User user, ActionType action, Long performedByUserId) {
        if (userHistoryRepository == null) {
            return; // Fallback safety
        }

        // Create and save the UserHistory record
        UserHistory history = UserHistory.builder()
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .mobile(user.getMobile())
                .username(user.getUsername())
                .uuid(user.getUuid())
                .action(action)
                .performedByUserId(user.getId() != null ? user.getId() : 0L)
                .build();

        userHistoryRepository.save(history);
    }
}
