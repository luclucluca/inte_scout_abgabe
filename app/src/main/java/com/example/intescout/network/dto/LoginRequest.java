package com.example.intescout.network.dto;

import java.io.Serializable;

public class LoginRequest implements Serializable {
    public String username;
    public String password;

    public LoginRequest() {}

    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }
}

