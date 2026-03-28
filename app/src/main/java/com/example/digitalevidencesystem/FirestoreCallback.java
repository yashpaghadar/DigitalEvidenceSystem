package com.example.digitalevidencesystem;

public interface FirestoreCallback<T> {
    void onComplete(T result);
}