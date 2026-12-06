package com.example.farmaciasrx.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import java.security.KeyStore;
import java.util.Date;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

public class SessionManager {

    private static final String PREFS_NAME = "farmacias_session";
    private static final String KEY_ALIAS = "FarmaciasRX_AES_Key";

    private static final String TOKEN_KEY = "access_token";
    private static final String IV_KEY = "token_iv";
    private static final String EXPIRATION_KEY = "expiration_time";

    private final SharedPreferences preferences;

    public SessionManager(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(String token, int expiresIn) throws Exception {

        byte[] iv = new byte[0];
        String encryptedToken;

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

        cipher.init(Cipher.ENCRYPT_MODE, getSecretKey());

        iv = cipher.getIV();

        byte[] encrypted = cipher.doFinal(token.getBytes("UTF-8"));

        encryptedToken = Base64.encodeToString(encrypted, Base64.DEFAULT);

        long expirationTime =
                System.currentTimeMillis() + (expiresIn * 1000L);

        preferences.edit()
                .putString(TOKEN_KEY, encryptedToken)
                .putString(IV_KEY, Base64.encodeToString(iv, Base64.DEFAULT))
                .putLong(EXPIRATION_KEY, expirationTime)
                .apply();
    }

    public String getToken() {

        long expirationTime = preferences.getLong(EXPIRATION_KEY, 0);

        if (System.currentTimeMillis() >= expirationTime) {
            clearSession();
            return null;
        }

        try {
            String encryptedToken = preferences.getString(TOKEN_KEY, null);
            String encodedIv = preferences.getString(IV_KEY, null);

            if (encryptedToken == null || encodedIv == null) {
                clearSession();
                return null;
            }

            byte[] encrypted = Base64.decode(encryptedToken, Base64.DEFAULT);
            byte[] iv = Base64.decode(encodedIv, Base64.DEFAULT);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

            cipher.init(
                    Cipher.DECRYPT_MODE,
                    getSecretKey(),
                    new GCMParameterSpec(128, iv)
            );

            byte[] decrypted = cipher.doFinal(encrypted);

            return new String(decrypted, "UTF-8");

        } catch (Exception e) {
            clearSession();
            return null;
        }
    }

    public boolean isSessionActive() {
        return getToken() != null;
    }

    public void clearSession() {
        preferences.edit().clear().apply();
    }

    private SecretKey getSecretKey() throws Exception {

        KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
        keyStore.load(null);

        if (keyStore.containsAlias(KEY_ALIAS)) {
            return (SecretKey) keyStore.getKey(KEY_ALIAS, null);
        }

        KeyGenerator keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                "AndroidKeyStore"
        );

        KeyGenParameterSpec spec = new KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT |
                        KeyProperties.PURPOSE_DECRYPT
        )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(
                        KeyProperties.ENCRYPTION_PADDING_NONE
                )
                .setRandomizedEncryptionRequired(true)
                .build();

        keyGenerator.init(spec);

        return keyGenerator.generateKey();
    }
}
