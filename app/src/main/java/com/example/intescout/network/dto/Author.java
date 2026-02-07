package com.example.intescout.network.dto;

import java.io.Serializable;

public class Author implements Serializable {
    public String id;
    public String firstName;
    public String lastName;
    public String bio; // optional, depending on API

    @Override
    public String toString() {
        return firstName + " " + lastName;
    }
}

