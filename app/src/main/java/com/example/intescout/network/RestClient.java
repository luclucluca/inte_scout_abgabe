package com.example.intescout.network;

import android.util.Log;

import com.google.gson.Gson;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import java.io.IOException;

/**
 * Minimal RestClient singleton with simple GET/POST helpers using OkHttp + Gson.
 */
public class RestClient {
    private static RestClient instance;
    private final OkHttpClient client;
    private final String baseUrl;
    private final Gson gson;
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    // Toggle verbose request/response logging
    public static boolean VERBOSE_LOG = true;
    private static final String TAG = "RestClient";

    private RestClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.client = new OkHttpClient();
        this.gson = new Gson();
    }

    /**
     * Initialize the singleton with the API base URL. Call once at app startup.
     */
    public static synchronized void init(String baseUrl) {
        if (instance == null) {
            instance = new RestClient(baseUrl);
        }
    }

    /**
     * Get the initialized RestClient instance.
     * @throws IllegalStateException if init(...) was not called first.
     */
    public static RestClient get() {
        if (instance == null) {
            throw new IllegalStateException("RestClient not initialized. Call RestClient.init(baseUrl) first.");
        }
        return instance;
    }

    public OkHttpClient getClient() {
        return client;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    // Simple GET that parses JSON into given class (T can be an array type like Student[])
    public <T> Call get(String path, Class<T> responseClass, RestCallback<T> callback) {
        String url = buildUrl(path);
        if (VERBOSE_LOG) Log.d(TAG, "GET request -> " + url);
        if (VERBOSE_LOG) Log.d(TAG, "CURL: " + toCurl("GET", url, ""));

        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        Call call = client.newCall(request);
        if (VERBOSE_LOG) Log.d(TAG, "Enqueuing GET call -> " + url);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError(e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    String body = response.body() != null ? response.body().string() : "";

                    // Debug log the response body to help troubleshooting parsing issues
                    Log.d(TAG, "GET " + url + " -> " + body);

                    if (!response.isSuccessful()) {
                        // include body in error so callers can display server messages
                        callback.onError(new IOException("HTTP " + response.code() + ": " + body));
                        return;
                    }

                    T obj = gson.fromJson(body, responseClass);
                    callback.onSuccess(obj);
                } catch (Exception ex) {
                    Log.e(TAG, "Error parsing response for " + url + ": " + ex.getMessage(), ex);
                    callback.onError(ex);
                } finally {
                    response.close();
                }
            }
        });

        return call;
    }

    // Simple POST that sends JSON (requestObj) and parses response into responseClass
    public <T> Call post(String path, Object requestObj, Class<T> responseClass, RestCallback<T> callback) {
        String json = gson.toJson(requestObj);
        String url = buildUrl(path);
        if (VERBOSE_LOG) Log.d(TAG, "POST request -> " + url + " | body: " + json);
        if (VERBOSE_LOG) Log.d(TAG, "CURL: " + toCurl("POST", url, json));

        RequestBody body = RequestBody.create(json, JSON);

        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .build();

        Call call = client.newCall(request);
        if (VERBOSE_LOG) Log.d(TAG, "Enqueuing POST call -> " + url);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError(e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    String respBody = response.body() != null ? response.body().string() : "";

                    // Debug log the response body
                    Log.d(TAG, "POST " + url + " -> " + respBody);

                    if (!response.isSuccessful()) {
                        // include body in error so callers can display server messages (400/401 bodies)
                        callback.onError(new IOException("HTTP " + response.code() + ": " + respBody));
                        return;
                    }

                    T obj = gson.fromJson(respBody, responseClass);
                    callback.onSuccess(obj);
                } catch (Exception ex) {
                    Log.e(TAG, "Error parsing response for " + url + ": " + ex.getMessage(), ex);
                    callback.onError(ex);
                } finally {
                    response.close();
                }
            }
        });

        return call;
    }

    // PUT that sends JSON (requestObj) and parses response into responseClass
    public <T> Call put(String path, Object requestObj, Class<T> responseClass, RestCallback<T> callback) {
        String json = gson.toJson(requestObj);
        String url = buildUrl(path);
        if (VERBOSE_LOG) Log.d(TAG, "PUT request -> " + url + " | body: " + json);
        if (VERBOSE_LOG) Log.d(TAG, "CURL: " + toCurl("PUT", url, json));

        RequestBody body = RequestBody.create(json, JSON);

        Request request = new Request.Builder()
                .url(url)
                .put(body)
                .build();

        Call call = client.newCall(request);
        if (VERBOSE_LOG) Log.d(TAG, "Enqueuing PUT call -> " + url);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError(e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    String respBody = response.body() != null ? response.body().string() : "";

                    // Debug log the response body
                    Log.d(TAG, "PUT " + url + " -> " + respBody);

                    if (!response.isSuccessful()) {
                        callback.onError(new IOException("HTTP " + response.code() + ": " + respBody));
                        return;
                    }

                    T obj = gson.fromJson(respBody, responseClass);
                    callback.onSuccess(obj);
                } catch (Exception ex) {
                    Log.e(TAG, "Error parsing response for " + url + ": " + ex.getMessage(), ex);
                    callback.onError(ex);
                } finally {
                    response.close();
                }
            }
        });

        return call;
    }

    // DELETE helper for endpoints that return no JSON body (callers receive null on success)
    public Call delete(String path, RestCallback<Void> callback) {
        String url = buildUrl(path);
        if (VERBOSE_LOG) Log.d(TAG, "DELETE request -> " + url);
        if (VERBOSE_LOG) Log.d(TAG, "CURL: " + toCurl("DELETE", url, ""));

        Request request = new Request.Builder()
                .url(url)
                .delete()
                .build();

        Call call = client.newCall(request);
        if (VERBOSE_LOG) Log.d(TAG, "Enqueuing DELETE call -> " + url);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError(e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    String respBody = response.body() != null ? response.body().string() : "";
                    Log.d(TAG, "DELETE " + url + " -> " + respBody);

                    if (!response.isSuccessful()) {
                        callback.onError(new IOException("HTTP " + response.code() + ": " + respBody));
                        return;
                    }

                    // success but no body expected
                    callback.onSuccess(null);
                } catch (Exception ex) {
                    Log.e(TAG, "Error in DELETE response for " + url + ": " + ex.getMessage(), ex);
                    callback.onError(ex);
                } finally {
                    response.close();
                }
            }
        });

        return call;
    }

    private String buildUrl(String path) {
        if (path.startsWith("http://") || path.startsWith("https://")) return path;
        if (!path.startsWith("/")) path = "/" + path;
        return baseUrl + path;
    }

    // helper: build a curl representation for easy copying to a terminal
    private String toCurl(String method, String url, String body) {
        StringBuilder sb = new StringBuilder();
        sb.append("curl -X ").append(method).append(" '").append(url).append("'");
        sb.append(" -H 'Content-Type: application/json'");
        if (body != null && !body.isEmpty()) {
            // escape single quotes in body for safe shell use
            String escaped = body.replace("'", "'\\''");
            sb.append(" -d '").append(escaped).append("'");
        }
        return sb.toString();
    }

    // TODO: add helper variants (headers, query params) as needed.
}
