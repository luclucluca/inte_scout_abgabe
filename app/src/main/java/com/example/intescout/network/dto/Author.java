package com.example.intescout.network.dto;

import java.io.Serializable;

public class Author implements Serializable {
    public int id;
    public String name;
    public String born;
    public String died;
    public String citizenship;
    public String education;
    public String knownFor;
    public String fields;

    @Override
    public String toString() {
        return name;
    }
}
