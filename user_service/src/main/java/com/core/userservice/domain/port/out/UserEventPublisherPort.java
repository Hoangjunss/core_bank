package com.core.userservice.domain.port.out;

import com.core.userservice.domain.model.User;

public interface UserEventPublisherPort {
    void publishUserRegistered(User user);
    void publishUserActivated(User user);
    void publishUserSuspended(User user);
}
