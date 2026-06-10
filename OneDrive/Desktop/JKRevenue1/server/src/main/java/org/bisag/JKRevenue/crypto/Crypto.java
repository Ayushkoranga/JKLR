package org.bisag.JKRevenue.crypto;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.ByteBuffer;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.MGF1ParameterSpec;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

@Component
@SuppressWarnings("null")
public class Crypto {

  private static final String CIPHER_ALGORITHM = "AES/GCM/NoPadding";
  private static final String RSA_OAEP_TRANSFORMATION = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding";
  private static final String RSA_ALGORITHM = "RSA";

  private static final int AES_KEY_BITS = 256;
  private static final int GCM_IV_BYTES = 12;
  private static final int GCM_TAG_BITS = 128;

  private static final SecureRandom SECURE_RANDOM = new SecureRandom();

  private RSAPublicKey publicServerKey;
  private RSAPublicKey publicClientKey;
  private RSAPrivateKey privateServerKey;
  private RSAPrivateKey privateClientKey;

  public Crypto() {
    // Load keys from classpath
    try {
      this.publicServerKey = loadPublicKeyFromResource("static/keys/publicA.pem");
      this.publicClientKey = loadPublicKeyFromResource("static/keys/publicB.pem");
      this.privateServerKey = loadPrivateKeyFromResource("static/keys/privateA.pem");
      this.privateClientKey = loadPrivateKeyFromResource("static/keys/privateB.pem");
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  // -----------------------------
  // Encryption / Decryption
  // -----------------------------
  public String encrypt(String plainText) throws Exception {

    // Load Keys based on x-client-type header
    HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
        .getRequest();

    boolean isMobileReq = "mobile".equalsIgnoreCase(request.getHeader("X-Client-Type"));

    KeyGenerator kg = KeyGenerator.getInstance("AES");
    kg.init(AES_KEY_BITS, SECURE_RANDOM);
    SecretKey ephemeralAesKey = kg.generateKey();
    byte[] aesKeyBytes = ephemeralAesKey.getEncoded();

    byte[] iv = new byte[GCM_IV_BYTES];
    SECURE_RANDOM.nextBytes(iv);

    Cipher aesCipher = Cipher.getInstance(
        CIPHER_ALGORITHM);
    aesCipher.init(Cipher.ENCRYPT_MODE, ephemeralAesKey, new GCMParameterSpec(GCM_TAG_BITS, iv));
    byte[] ciphertext = aesCipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

    Cipher rsaCipher = Cipher.getInstance(
        RSA_OAEP_TRANSFORMATION);
    rsaCipher.init(Cipher.ENCRYPT_MODE, isMobileReq ? publicServerKey : publicClientKey,
        new OAEPParameterSpec("SHA-256", "MGF1", MGF1ParameterSpec.SHA256, PSource.PSpecified.DEFAULT));
    byte[] encAesKey = rsaCipher.doFinal(aesKeyBytes);

    ByteBuffer bb = ByteBuffer.allocate(4 + encAesKey.length + iv.length
        + ciphertext.length);
    bb.putInt(encAesKey.length);
    bb.put(encAesKey);
    bb.put(iv);
    bb.put(ciphertext);

    return Base64.getEncoder().encodeToString(bb.array());
  }

  public String decrypt(String base64Envelope) throws Exception {
    byte[] envelope = Base64.getDecoder().decode(base64Envelope);
    ByteBuffer bb = ByteBuffer.wrap(envelope);

    int encKeyLen = bb.getInt();
    byte[] encAesKey = new byte[encKeyLen];
    bb.get(encAesKey);

    byte[] iv = new byte[GCM_IV_BYTES];
    bb.get(iv);

    byte[] cipherBytes = new byte[bb.remaining()];
    bb.get(cipherBytes);

    Cipher rsaCipher = Cipher.getInstance(RSA_OAEP_TRANSFORMATION);
    rsaCipher.init(Cipher.DECRYPT_MODE, privateServerKey,
        new OAEPParameterSpec("SHA-256", "MGF1", MGF1ParameterSpec.SHA256, PSource.PSpecified.DEFAULT));
    byte[] aesKeyBytes = rsaCipher.doFinal(encAesKey);

    SecretKey aesKey = new SecretKeySpec(aesKeyBytes, "AES");
    Cipher aesCipher = Cipher.getInstance(CIPHER_ALGORITHM);
    aesCipher.init(Cipher.DECRYPT_MODE, aesKey, new GCMParameterSpec(GCM_TAG_BITS, iv));

    return new String(aesCipher.doFinal(cipherBytes), StandardCharsets.UTF_8);
  }

    public String decryptFromClient(String base64Envelope) throws Exception {
    byte[] envelope = Base64.getDecoder().decode(base64Envelope);
    ByteBuffer bb = ByteBuffer.wrap(envelope);

    int encKeyLen = bb.getInt();
    byte[] encAesKey = new byte[encKeyLen];
    bb.get(encAesKey);

    byte[] iv = new byte[GCM_IV_BYTES];
    bb.get(iv);

    byte[] cipherBytes = new byte[bb.remaining()];
    bb.get(cipherBytes);

    Cipher rsaCipher = Cipher.getInstance(RSA_OAEP_TRANSFORMATION);
    rsaCipher.init(Cipher.DECRYPT_MODE, privateClientKey,
        new OAEPParameterSpec("SHA-256", "MGF1", MGF1ParameterSpec.SHA256, PSource.PSpecified.DEFAULT));
    byte[] aesKeyBytes = rsaCipher.doFinal(encAesKey);

    SecretKey aesKey = new SecretKeySpec(aesKeyBytes, "AES");
    Cipher aesCipher = Cipher.getInstance(CIPHER_ALGORITHM);
    aesCipher.init(Cipher.DECRYPT_MODE, aesKey, new GCMParameterSpec(GCM_TAG_BITS, iv));

    return new String(aesCipher.doFinal(cipherBytes), StandardCharsets.UTF_8);
  }

  // -----------------------------
  // Classpath PEM loaders
  // -----------------------------

  private RSAPublicKey loadPublicKeyFromResource(String resourcePath) throws Exception {
    ClassPathResource res = new ClassPathResource(resourcePath);
    try (InputStream is = res.getInputStream()) {
      String pem = new String(is.readAllBytes(), StandardCharsets.US_ASCII)
          .replaceAll("-----BEGIN PUBLIC KEY-----", "")
          .replaceAll("-----END PUBLIC KEY-----", "")
          .replaceAll("\\s", "");
      byte[] keyBytes = Base64.getDecoder().decode(pem);
      return (RSAPublicKey) KeyFactory.getInstance(RSA_ALGORITHM)
          .generatePublic(new java.security.spec.X509EncodedKeySpec(keyBytes));
    }
  }

  private RSAPrivateKey loadPrivateKeyFromResource(String resourcePath) throws Exception {
    ClassPathResource res = new ClassPathResource(resourcePath);
    try (InputStream is = res.getInputStream()) {
      String pem = new String(is.readAllBytes(), StandardCharsets.US_ASCII)
          .replaceAll("-----BEGIN PRIVATE KEY-----", "")
          .replaceAll("-----END PRIVATE KEY-----", "")
          .replaceAll("\\s", "");
      byte[] keyBytes = Base64.getDecoder().decode(pem);
      return (RSAPrivateKey) KeyFactory.getInstance(RSA_ALGORITHM)
          .generatePrivate(new java.security.spec.PKCS8EncodedKeySpec(keyBytes));
    }
  }
}
