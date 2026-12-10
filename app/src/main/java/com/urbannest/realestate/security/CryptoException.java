package com.urbannest.realestate.security;

/** Thrown when encryption fails. The message never includes customer information. */
public class CryptoException extends RuntimeException {
    public CryptoException(String message) {
        super(message);
    }
}
