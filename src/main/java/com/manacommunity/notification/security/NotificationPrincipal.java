package com.manacommunity.notification.security;

import lombok.Getter;

@Getter
public class NotificationPrincipal {

    private final Long userId;
    private final Long communityId;
    private final String email;

    public NotificationPrincipal(Long userId, Long communityId, String email) {
        this.userId = userId;
        this.communityId = communityId;
        this.email = email;
    }

    public Long getId() {
        return userId;
    }

    @Override
    public String toString() {
        return "NotificationPrincipal{userId=" + userId + ", communityId=" + communityId + ", email='" + email + "'}";
    }
}
