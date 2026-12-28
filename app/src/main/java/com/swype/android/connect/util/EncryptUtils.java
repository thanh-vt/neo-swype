package com.swype.android.connect.util;

import com.swype.android.connect.ConnectManager;
import com.swype.android.connect.compat.Base64;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.spec.RSAPublicKeySpec;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

/* JADX INFO: loaded from: classes.dex */
public class EncryptUtils {
    private static final String publicKeyExponent = "10001";
    private static final String publicKeyModulus = "b62a557144ca38d42e69cb430a08d629066fc687713ec7c11c2825369a48b97756d7eb958d7b4eef9786a2467bccfa4dae228709b12efcfadaf8fea6dd149df77db523fd41758a0ca7de1d6765936960b6bcaaaac8029d9214983a19298318dfe4289f1dc8978ee49a158ec3fdf44fd44617444576d288c0c9289a7bcec6f6c5";
    private static final String secretKey = "75DE491A38FD348E06C1B0313A97CB00";

    public static byte[] getBytesOfFile(String filename) {
        FileInputStream fis = null;
        try {
            File licenseFile = new File(filename);
            fis = new FileInputStream(licenseFile);
            int size = fis.available();
            if (size > 0) {
                byte[] data = new byte[size];
                fis.read(data);
                return data;
            }
        } catch (IOException e) {
            Logger.d("Could not open the file: " + filename);
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e2) {
                }
            }
        }
        return null;
    }

    public static final String md5(byte[] bytes) {
        if (bytes == null) {
            return ConnectManager.EMPTY;
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            digest.update(bytes);
            byte[] messageDigest = digest.digest();
            StringBuffer hexString = new StringBuffer();
            for (int i = 0; i < messageDigest.length; i++) {
                String b = Integer.toHexString(messageDigest[i] & 255);
                if ((messageDigest[i] & 255) < 16) {
                    b = "0" + b;
                }
                hexString.append(b);
            }
            return hexString.toString();
        } catch (OutOfMemoryError e) {
            Logger.e("Out of Memory attempting to generate an MD5: " + e.getMessage());
            return ConnectManager.EMPTY;
        } catch (NoSuchAlgorithmException e2) {
            Logger.e("Error getting the md5!!");
            return ConnectManager.EMPTY;
        }
    }

    public static final String md5(File file) {
        if (file == null || !file.isFile()) {
            return ConnectManager.EMPTY;
        }
        try (BufferedInputStream input = new BufferedInputStream(new FileInputStream(file))) {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) {
                digest.update(buffer, 0, count);
            }
            StringBuilder result = new StringBuilder(32);
            for (byte value : digest.digest()) {
                result.append(String.format(java.util.Locale.ROOT, "%02x", value & 255));
            }
            return result.toString();
        } catch (IOException | NoSuchAlgorithmException | SecurityException e) {
            Logger.e("Unable to generate MD5 for file: " + e.getMessage());
            return ConnectManager.EMPTY;
        }
    }

    public static final String encryptString(String raw) {
        if (raw == null) {
            return null;
        }
        byte[] stats = secretEncrypt(raw);
        return Base64.encodeToString(stats);
    }

    public static final String decryptString(String raw) {
        if (raw == null) {
            return null;
        }
        byte[] base64 = Base64.decode(raw);
        return secretDecrypt(base64);
    }

    public static final byte[] secretEncrypt(String message) {
        SecretKeySpec key = new SecretKeySpec(secretKey.getBytes(), "AES");
        try {
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(1, key);
            return cipher.doFinal(message.getBytes());
        } catch (Exception e) {
            return null;
        }
    }

    public static final String secretDecrypt(byte[] raw) {
        SecretKeySpec key = new SecretKeySpec(secretKey.getBytes(), "AES");
        try {
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(2, key);
            return new String(cipher.doFinal(raw));
        } catch (Exception e) {
            return null;
        }
    }

    public static final byte[] decrypt(byte[] message) {
        byte[] raw_aeskey;
        byte[] aesKey = decryptAESKey(message);
        if (aesKey != null && (raw_aeskey = strToBytes(new String(aesKey))) != null) {
            SecretKeySpec skeySpec = new SecretKeySpec(raw_aeskey, "AES");
            try {
                Cipher cipher = Cipher.getInstance("AES");
                cipher.init(2, skeySpec);
                byte[] cipherData = cipher.doFinal(message, 128, message.length - 128);
                return cipherData;
            } catch (Exception e) {
            }
        }
        return null;
    }

    private static byte[] decryptAESKey(byte[] message) {
        BigInteger modulus = new BigInteger(publicKeyModulus, 16);
        BigInteger exponent = new BigInteger(publicKeyExponent, 16);
        RSAPublicKeySpec keySpec = new RSAPublicKeySpec(modulus, exponent);
        try {
            KeyFactory fact = KeyFactory.getInstance("RSA");
            PublicKey pubKey = fact.generatePublic(keySpec);
            Cipher cipher = Cipher.getInstance("RSA/ECB/Pkcs1Padding");
            cipher.init(2, pubKey);
            byte[] cipherData = cipher.doFinal(message, 0, 128);
            return cipherData;
        } catch (Exception e) {
            return null;
        }
    }

    public static byte[] strToBytes(String data) {
        byte[] result = new byte[data.length() / 2];
        for (int i = 0; i < data.length(); i += 2) {
            try {
                String num = data.substring(i, i + 2);
                int high = Integer.parseInt(num, 16);
                result[i / 2] = (byte) (high & 255);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return result;
    }
}
