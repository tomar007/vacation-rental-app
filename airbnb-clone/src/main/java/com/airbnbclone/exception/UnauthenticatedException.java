package com.airbnbclone.exception;

public class UnauthenticatedException extends RuntimeException {
    public UnauthenticatedException(String message) { super(message); }
}
