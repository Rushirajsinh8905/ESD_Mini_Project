package com.esd.placement.security;

public enum Role {
    ADMIN("ROLE_ADMIN"),
    USER("ROLE_USER");

    private final String authority;

    Role(String authority) { this.authority = authority; }
    public String authority() { return authority; }
}
