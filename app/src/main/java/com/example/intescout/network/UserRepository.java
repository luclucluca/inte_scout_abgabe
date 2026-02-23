package com.example.intescout.network;

import com.example.intescout.network.dto.AdminUser;

import okhttp3.Call;

/**
 * Small wrapper around RestClient for user-related endpoints. Keeps endpoint paths in one place.
 */
public class UserRepository {

    private static final String ADMINS_PATH = "/admins";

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
}
