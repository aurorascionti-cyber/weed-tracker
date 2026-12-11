package com.weedtracker.app;

import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;

import java.security.KeyStore;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * Helper per la cifratura dei dati sensibili salvati in SharedPreferences.
 * Utilizza Android Keystore per conservare la chiave AES in modo sicuro
 * (hardware-backed quando disponibile).
 *
 * La chiave è conservata nell'Android Keystore sotto l'alias "weed_tracker_aes".
 * I dati vengono cifrati con AES/GCM/NoPadding.
 */
public class CryptoHelper {

    private static final String KEY_ALIAS = "weed_tracker_aes";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int IV_LENGTH_BYTES = 12;

    private final Context context;

    public CryptoHelper(Context context) {
        this.context = context;
    }

    /**
     * Cifra una stringa e restituisce il risultato in Base64.
     * Restituisce null in caso di errore.
     */
    public String encrypt(String plaintext) {
        if (plaintext == null) {
            return null;
        }
        try {
            SecretKey key = getOrCreateKey();
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            byte[] iv = new byte[IV_LENGTH_BYTES];
            new java.security.SecureRandom().nextBytes(iv);
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, iv));
            byte[] ciphertext = cipher.doFinal(plaintext.getBytes("UTF-8"));

            byte[] combined = new byte[iv.length + ciphertext.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(ciphertext, 0, combined, iv.length, ciphertext.length);

            return android.util.Base64.encodeToString(combined, android.util.Base64.DEFAULT);
        } catch (Exception e) {
            android.util.Log.e("WEED_TRACKER_CRYPTO", "Errore cifratura", e);
            return null;
        }
    }

    /**
     * Decifra una stringa cifrata con {@link #encrypt}.
     * Se la decifratura fallisce (es. dati salvati in chiaro da versioni precedenti),
     * restituisce la stringa originale così com'è per garantire la retrocompatibilità.
     */
    public String decrypt(String ciphertextBase64) {
        if (ciphertextBase64 == null) {
            return null;
        }
        try {
            byte[] combined = android.util.Base64.decode(ciphertextBase64, android.util.Base64.DEFAULT);
            if (combined.length <= IV_LENGTH_BYTES) {
                // Non sembra cifrato: restituisco così com'è (retrocompatibilità)
                return ciphertextBase64;
            }

            SecretKey key = getOrCreateKey();
            byte[] iv = new byte[IV_LENGTH_BYTES];
            byte[] ciphertext = new byte[combined.length - IV_LENGTH_BYTES];
            System.arraycopy(combined, 0, iv, 0, IV_LENGTH_BYTES);
            System.arraycopy(combined, IV_LENGTH_BYTES, ciphertext, 0, ciphertext.length);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));
            byte[] plaintext = cipher.doFinal(ciphertext);
            return new String(plaintext, "UTF-8");
        } catch (Exception e) {
            // Se non riesce a decifrare, potrebbe essere un dato in chiaro di versioni precedenti.
            android.util.Log.w("WEED_TRACKER_CRYPTO", "Decifratura fallita, ritorno dato in chiaro", e);
            return ciphertextBase64;
        }
    }

    private SecretKey getOrCreateKey() throws Exception {
        KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
        keyStore.load(null);

        if (!keyStore.containsAlias(KEY_ALIAS)) {
            KeyGenerator keyGenerator = KeyGenerator.getInstance(
                    KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
            keyGenerator.init(new KeyGenParameterSpec.Builder(
                    KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setRandomizedEncryptionRequired(false)
                    .build());
            keyGenerator.generateKey();
        }

        return ((KeyStore.SecretKeyEntry) keyStore.getEntry(KEY_ALIAS, null)).getSecretKey();
    }
}