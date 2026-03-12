package pettopia.api.com.enums;

/**
 * Enumeration representing the status of a VIP membership.
 */
public enum VipStatus {
    ACTIVE("Active VIP membership"),
    EXPIRED("VIP membership has expired"),
    CANCELLED("VIP membership has been cancelled");

    private final String description;

    VipStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

