package com.example.intescout.network.dto;

import java.io.Serializable;

public class AuthorSearchResponse implements Serializable {
    public String query;
    public int count;
    public Author[] results;
}

