package com.github.ivan_cristiuc.investtrack.dto.response;

import com.github.ivan_cristiuc.investtrack.enums.RoleType;

public class AuthResponse {

    private String username;

    private RoleType roleType;

    private String token;

    private String tokenType;

    public AuthResponse() {
    }

    public AuthResponse(String username, RoleType roleType, String token, String tokenType) {
        this.username = username;
        this.roleType = roleType;
        this.token = token;
        this.tokenType = tokenType;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public RoleType getRoleType() {
        return roleType;
    }

    public void setRoleType(RoleType roleType) {
        this.roleType = roleType;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }
}
