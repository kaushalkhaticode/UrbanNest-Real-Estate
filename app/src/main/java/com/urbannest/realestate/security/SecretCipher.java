package com.urbannest.realestate.security;

public interface SecretCipher {
    String encrypt(String plaintext);

    String decrypt(String ciphertext);
}
