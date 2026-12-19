package com.example.familybudgethome.data.models;

public enum Role {
    ADMIN("Admin", "admin"),
    LEADER("Líder", "lider"),
    MEMBER("Member", "member"),
    PENDING("Pendente", "pending");

    private final String displayName;
    private final String value;

    Role(String displayName, String value) {
        this.displayName = displayName;
        this.value = value;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getValue() {
        return value;
    }


    public static Role fromValue(String value) {
        if (value != null) {
            for (Role role : values()) {
                if (role.getValue().equalsIgnoreCase(value)) {
                    return role;
                }
            }
        }
        return PENDING;
    }
}
