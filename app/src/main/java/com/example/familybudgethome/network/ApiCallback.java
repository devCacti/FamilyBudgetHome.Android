package com.example.familybudgethome.network;

public interface ApiCallback<T> {
    void onSuccess(T response);
    void onError(String errorMessage);
}
