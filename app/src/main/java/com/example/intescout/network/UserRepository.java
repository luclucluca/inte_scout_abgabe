package com.example.intescout.network;

import com.example.intescout.network.dto.AdminUser;
import com.example.intescout.network.dto.Author;
import com.example.intescout.network.dto.CreateAuthorRequest;
import com.example.intescout.network.dto.Student;

import okhttp3.Call;

/**
 * Small wrapper around RestClient for user-related endpoints. Keeps endpoint paths in one place.
 */
public class UserRepository {

    private static final String ADMINS_PATH = "/admins";
    private static final String STUDENTS_PATH = "/students";

    public static Call listAdmins(RestCallback<AdminUser[]> callback) {
        return RestClient.get().get(ADMINS_PATH, AdminUser[].class, callback);
    }

    public static Call deleteAdmin(String username, RestCallback<Void> callback) {
        // construct delete path, encode username if necessary
        String path = ADMINS_PATH + "/" + username;
        return RestClient.get().delete(path, callback);
    }

    public static Call createAdmin(AdminUser user, RestCallback<AdminUser> callback) {
        return RestClient.get().post(ADMINS_PATH, user, AdminUser.class, callback);
    }

    public static Call updateAdmin(String username, AdminUser user, RestCallback<AdminUser> callback) {
        String path = ADMINS_PATH + "/" + username;
        return RestClient.get().put(path, user, AdminUser.class, callback);
    }

    public static Call listStudents(RestCallback<Student[]> callback) {
        return RestClient.get().get(STUDENTS_PATH, Student[].class, callback);
    }

    public static Call createStudent(String studentId, RestCallback<Void> callback) {
        String path = STUDENTS_PATH + "/" + studentId;
        return RestClient.get().post(path, new Object(), Void.class, callback);
    }

    private static final String AUTHORS_PATH = "/authors";

    public static Call createAuthor(CreateAuthorRequest request, RestCallback<Author> callback) {
        return RestClient.get().post(AUTHORS_PATH, request, Author.class, callback);
    }

    public static Call deleteStudent(String studentId, RestCallback<Void> callback) {
        String path = STUDENTS_PATH + "/" + studentId;
        return RestClient.get().delete(path, callback);
    }
}
