package com.example.intescout.network.dto;

import java.io.Serializable;

public class LoginResponse implements Serializable {
    public boolean success;
    public User user; // nested user object

    public static class User implements Serializable {
        public String username;
        // other non-password fields may be present
    }
}

