package com.foodshare.common;

public final class Constants {

    public static final class FoodStatus {
        public static final int PENDING = 0;
        public static final int APPROVED = 1;
        public static final int REJECTED = 2;
        public static final int OFF_SHELF = 3;

        private FoodStatus() {
        }
    }

    public static final class FoodDifficulty {
        public static final int DEFAULT = 1;

        private FoodDifficulty() {
        }
    }

    public static final class CommentStatus {
        public static final int ACTIVE = 1;

        private CommentStatus() {
        }
    }

    public static final class CategoryStatus {
        public static final int ACTIVE = 1;

        private CategoryStatus() {
        }
    }

    public static final class ParentId {
        public static final long ROOT = 0L;

        private ParentId() {
        }
    }

    public static final class Defaults {
        public static final int ZERO = 0;
        public static final int ONE = 1;
        public static final int NEGATIVE_ONE = -1;

        private Defaults() {
        }
    }

    public static final class UserRole {
        public static final int NORMAL = 0;
        public static final int ADMIN = 1;

        private UserRole() {
        }
    }

    public static final class UserStatus {
        public static final int ACTIVE = 1;

        private UserStatus() {
        }
    }

    public static final class LikeTargetType {
        public static final int FOOD = 1;
        public static final int COMMENT = 2;

        private LikeTargetType() {
        }
    }

    public static final class NotificationType {
        public static final int LIKE = 1;
        public static final int COMMENT = 2;
        public static final int FOLLOW = 3;
        public static final int AUDIT = 4;

        private NotificationType() {
        }
    }

    public static final class NotificationReadStatus {
        public static final int UNREAD = 0;
        public static final int READ = 1;

        private NotificationReadStatus() {
        }
    }

    public static final class Limits {
        public static final int HOT_FOOD_LIMIT = 10;
        public static final int DASHBOARD_DAYS = 7;

        private Limits() {
        }
    }

    public static final class Pagination {
        public static final int DEFAULT_PAGE_NUM = 1;
        public static final int DEFAULT_PAGE_SIZE = 10;
        public static final int MAX_PAGE_SIZE = 50;
        public static final String DEFAULT_PAGE_NUM_STR = "1";
        public static final String DEFAULT_PAGE_SIZE_STR = "10";

        private Pagination() {
        }
    }

    public static final class Security {
        public static final String BEARER_PREFIX = "Bearer ";
        public static final int BEARER_PREFIX_LENGTH = 7;
        public static final String TOKEN_KEY_PREFIX = "user:token:";
        public static final int TOKEN_TTL_DAYS = 7;
        public static final String PASSWORD_RESET_TICKET_PREFIX = "foodshare:user:pwd-reset:ticket:";
        public static final String PASSWORD_RESET_INVALID_AFTER_PREFIX = "foodshare:user:pwd-reset:invalid-after:";
        public static final int PASSWORD_RESET_TICKET_TTL_MINUTES = 5;
        public static final int PASSWORD_RESET_INVALID_AFTER_TTL_DAYS = 30;

        private Security() {
        }
    }

    public static final class Cache {
        public static final int CATEGORY_TTL_MINUTES = 30;
        public static final int SITE_BACKGROUND_TTL_MINUTES = 30;
        public static final int HOT_FOOD_TTL_MINUTES = 10;

        private Cache() {
        }
    }

    private Constants() {
    }
}
