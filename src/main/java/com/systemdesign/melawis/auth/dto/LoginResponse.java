package com.systemdesign.melawis.auth.dto;

import com.systemdesign.melawis.user.dto.UserResponse;

/**
 * Response DTO returned after successful login.
 *
 * tokenType is usually "Bearer".
 */
public class LoginResponse {

    private String token;
    private String tokenType;
    private long expiresIn;
    private UserResponse user;

    public LoginResponse() {
    }

    public LoginResponse(String token, String tokenType, long expiresIn, UserResponse user) {
        this.token = token;
        this.tokenType = tokenType;
        this.expiresIn = expiresIn;
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public long getExpiresIn() {
        return expiresIn;
    }

    public UserResponse getUser() {
        return user;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public void setExpiresIn(long expiresIn) {
        this.expiresIn = expiresIn;
    }

    public void setUser(UserResponse user) {
        this.user = user;
    }
}