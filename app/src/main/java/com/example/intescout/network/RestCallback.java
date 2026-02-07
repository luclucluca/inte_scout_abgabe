package com.example.intescout.network;

public interface RestCallback<T> {
    void onSuccess(T result);
    void onError(Throwable t);
}
