package com.jk.explore.aws.kms;

import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import software.amazon.awssdk.core.SdkBytes;

/**
 * A chest at home: the contents, locked with a small key, and beside it the small key, locked by the bank.
 * This is called envelope encryption. Whoever steals the whole chest has only locked things.
 */
record Chest(byte[] nonce, byte[] contents, SdkBytes lockedKey) {

    private static final int NONCE_BYTES = 12;
    private static final int TAG_BITS = 128;

    /** The open small key is used here once, and is not kept. */
    static Chest lock(byte[] contents, byte[] smallKey, SdkBytes lockedKey) throws GeneralSecurityException {
        byte[] nonce = new byte[NONCE_BYTES];
        new SecureRandom().nextBytes(nonce);
        return new Chest(nonce, cipher(Cipher.ENCRYPT_MODE, smallKey, nonce).doFinal(contents), lockedKey);
    }

    byte[] open(byte[] smallKey) throws GeneralSecurityException {
        return cipher(Cipher.DECRYPT_MODE, smallKey, nonce).doFinal(contents);
    }

    private static Cipher cipher(int mode, byte[] key, byte[] nonce) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(mode, new SecretKeySpec(key, "AES"), new GCMParameterSpec(TAG_BITS, nonce));
        return cipher;
    }
}
