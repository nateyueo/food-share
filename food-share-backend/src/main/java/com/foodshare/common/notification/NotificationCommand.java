package com.foodshare.common.notification;

public final class NotificationCommand {

    private final Long userId;
    private final Long senderId;
    private final int type;
    private final String content;
    private final Long targetId;
    private final boolean skipIfSelf;

    private NotificationCommand(Builder builder) {
        this.userId = builder.userId;
        this.senderId = builder.senderId;
        this.type = builder.type;
        this.content = builder.content;
        this.targetId = builder.targetId;
        this.skipIfSelf = builder.skipIfSelf;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Long getUserId() {
        return userId;
    }

    public Long getSenderId() {
        return senderId;
    }

    public int getType() {
        return type;
    }

    public String getContent() {
        return content;
    }

    public Long getTargetId() {
        return targetId;
    }

    public boolean isSkipIfSelf() {
        return skipIfSelf;
    }

    public static final class Builder {
        private Long userId;
        private Long senderId;
        private int type;
        private String content;
        private Long targetId;
        private boolean skipIfSelf;

        private Builder() {
        }

        public Builder userId(Long value) {
            this.userId = value;
            return this;
        }

        public Builder senderId(Long value) {
            this.senderId = value;
            return this;
        }

        public Builder type(int value) {
            this.type = value;
            return this;
        }

        public Builder content(String value) {
            this.content = value;
            return this;
        }

        public Builder targetId(Long value) {
            this.targetId = value;
            return this;
        }

        public Builder skipIfSelf(boolean value) {
            this.skipIfSelf = value;
            return this;
        }

        public NotificationCommand build() {
            return new NotificationCommand(this);
        }
    }
}
