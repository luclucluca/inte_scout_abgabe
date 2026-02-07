package com.example.intescout.network.dto;

import java.io.Serializable;

/**
 * Model for the /students/:id/exists response, e.g. {"id":"S20230001","exists":true}
 */
public class StudentExists implements Serializable {
    public String id;
    public boolean exists;
}

