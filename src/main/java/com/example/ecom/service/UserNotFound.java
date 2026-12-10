package com.example.ecom.service;

public class UserNotFound extends RuntimeException {

    public UserNotFound() {
        super("User Not Found");
    }
    public UserNotFound(String s) {
        super(s);
    }
}
