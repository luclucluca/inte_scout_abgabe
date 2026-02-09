package com.example.intescout.activity;

import java.io.Serializable;

public class Person implements Serializable {
    public int id; // server provides numeric id
    public String name;
    public String born;
    public String died;
    public String citizenship;
    public String education;
    public String knownFor;
    public String fields;
}
