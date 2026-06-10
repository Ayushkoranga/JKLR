// package org.bisag.JKRevenue.crypto;

// import java.io.IOException;
// import java.io.InputStream;
// import java.io.OutputStream;
// import java.math.BigInteger;
// import java.nio.ByteBuffer;
// import java.nio.charset.StandardCharsets;
// import java.nio.file.*;
// import java.nio.file.attribute.PosixFilePermission;
// import java.security.*;
// import java.security.cert.Certificate;
// import java.security.cert.CertificateFactory;
// import java.security.interfaces.RSAPrivateKey;
// import java.security.interfaces.RSAPublicKey;
// import java.security.spec.*;
// import java.util.Arrays;
// import java.util.Base64;
// import java.util.Date;
// import java.util.EnumSet;
// import java.util.Set;
// import java.util.concurrent.atomic.AtomicBoolean;
// import javax.crypto.*;
// import javax.crypto.spec.GCMParameterSpec;
// import javax.crypto.spec.OAEPParameterSpec;
// import javax.crypto.spec.PSource;
// import javax.crypto.spec.SecretKeySpec;

// import org.bouncycastle.asn1.x500.X500Name;
// import org.bouncycastle.asn1.x509.SubjectPublicKeyInfo;
// import org.bouncycastle.cert.X509CertificateHolder;
// import org.bouncycastle.cert.X509v3CertificateBuilder;
// import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
// import org.bouncycastle.operator.ContentSigner;
// import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
// import org.springframework.stereotype.Component;

// @Component
// public class Crypto_Auto_Key_Gen {

//     // Keep names similar to original where helpful
//     private static final String CIPHER_ALGORITHM = "AES/GCM/NoPadding";
//     private static final String RSA_OAEP_TRANSFORMATION = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding";
//     private static final String RSA_ALGORITHM = "RSA";
//     private static final int RSA_KEY_SIZE_BITS = 2048;

//     // AES/GCM settings
//     private static final int AES_KEY_BITS = 256;
//     private static final int GCM_IV_BYTES = 96; // 96 bits, recommended
//     private static final int GCM_TAG_BITS = 128;

//     // Envelope: [4-byte BE length][rsaEncKey][iv][ciphertext]
//     private static final SecureRandom SECURE_RANDOM = new SecureRandom();

//     // Keys (volatile for safe publication)
//     private volatile RSAPublicKey publicKey;
//     private volatile RSAPrivateKey privateKey;

//     // Key storage configuration
//     private static final Path KEY_DIR;
//     private static final Path PUBLIC_PEM;
//     private static final Path PRIVATE_PEM;
//     private static final Path PKCS12_FILE;
//     private static final String PKCS12_ALIAS = "hybrid";
//     private static final char[] DEFAULT_PKCS12_PASSWORD = System.getProperty("crypto.pkcs12.password",
//             System.getenv().getOrDefault("CRYPTO_PKCS12_PASSWORD", "changeit")).toCharArray();

//     // One-time init flag
//     private final AtomicBoolean initialized = new AtomicBoolean(false);

//     static {
//         String dir = System.getProperty("crypto.key.dir",
//                 System.getenv().getOrDefault("CRYPTO_KEY_DIR", "keys"));
//         KEY_DIR = Path.of(dir);
//         PUBLIC_PEM = KEY_DIR.resolve("public.pem");
//         PRIVATE_PEM = KEY_DIR.resolve("private.pem");
//         PKCS12_FILE = KEY_DIR.resolve("keystore.p12");
//     }

//     public Crypto_Auto_Key_Gen() {
//         try {
//             ensureKeysInitialized();
//         } catch (Exception ex) {
//             System.err.println("--- Error initializing Crypto keys ---");
//             ex.printStackTrace();
//         }
//     }

//     private void ensureKeysInitialized() throws Exception {
//         if (!initialized.compareAndSet(false, true))
//             return; // already initialized

//         // prepare directory
//         try {
//             Files.createDirectories(KEY_DIR);
//         } catch (Exception e) {
//             // Fail early if directory cannot be created
//             throw new IOException("Unable to create key directory: " + KEY_DIR, e);
//         }

//         // Attempt load in order: PEM -> PKCS12 -> generate new and persist
//         boolean loaded = false;

//         if (Files.exists(PUBLIC_PEM) && Files.exists(PRIVATE_PEM)) {
//             try {
//                 loadKeyPairFromPem(PUBLIC_PEM, PRIVATE_PEM);
//                 loaded = true;
//             } catch (Exception e) {
//                 System.err.println("Failed to load PEM keys, will try PKCS12: " + e.getMessage());
//             }
//         }

//         if (!loaded && Files.exists(PKCS12_FILE)) {
//             try {
//                 loadFromPKCS12(PKCS12_FILE, PKCS12_ALIAS, DEFAULT_PKCS12_PASSWORD);
//                 loaded = true;
//             } catch (Exception e) {
//                 System.err.println("Failed to load PKCS12 keystore, will generate new keys: " + e.getMessage());
//             }
//         }

//         if (!loaded) {
//             // generate and persist
//             synchronized (this) {
//                 generateRSAKeyPair();
//                 // save PEM (required)
//                 try {
//                     saveKeyPairToPem(PUBLIC_PEM, PRIVATE_PEM);
//                     setRestrictedFilePermissions(PRIVATE_PEM);
//                 } catch (Exception e) {
//                     System.err.println("Failed to save PEM keys: " + e.getMessage());
//                 }

//                 // attempt to save PKCS12 (best-effort)
//                 try {
//                     saveToPKCS12(PKCS12_FILE, PKCS12_ALIAS, DEFAULT_PKCS12_PASSWORD);
//                     setRestrictedFilePermissions(PKCS12_FILE);
//                 } catch (Exception e) {
//                     // not fatal; continue with PEM keys
//                     System.err.println("Failed to save PKCS12 keystore (non-fatal): " + e.getMessage());
//                 }
//             }
//         }
//     }

//     // -----------------------------
//     // Key generation / accessors
//     // -----------------------------
//     private synchronized void generateRSAKeyPair() throws NoSuchAlgorithmException {
//         KeyPairGenerator kpg = KeyPairGenerator.getInstance(RSA_ALGORITHM);
//         kpg.initialize(RSA_KEY_SIZE_BITS, SECURE_RANDOM);
//         KeyPair kp = kpg.generateKeyPair();
//         this.publicKey = (RSAPublicKey) kp.getPublic();
//         this.privateKey = (RSAPrivateKey) kp.getPrivate();
//     }

//     public RSAPublicKey getPublicKey() {
//         return publicKey;
//     }

//     public RSAPrivateKey getPrivateKey() {
//         return privateKey;
//     }

//     // Allow explicitly loading keys from PEM files
//     public synchronized void loadKeyPairFromPem(Path publicPemPath, Path privatePemPath) throws Exception {
//         this.publicKey = loadPublicKeyFromPem(publicPemPath);
//         this.privateKey = loadPrivateKeyFromPem(privatePemPath);
//     }

//     public synchronized void saveKeyPairToPem(Path publicPemPath, Path privatePemPath) throws IOException {
//         if (publicKey == null || privateKey == null)
//             throw new IllegalStateException("Keys not initialized");
//         savePublicKeyPem(publicKey, publicPemPath);
//         savePrivateKeyPem(privateKey, privatePemPath);
//         setRestrictedFilePermissions(privatePemPath);
//     }

//     // -----------------------------
//     // Encrypt / Decrypt (ephemeral AES key)
//     // -----------------------------

//     /**
//      * Encrypt plaintext (UTF-8) using ephemeral AES key:
//      * - Generates ephemeral AES-256 key
//      * - AES-GCM encrypts plaintext with random 12-byte IV
//      * - RSA-OAEP(SHA-256) encrypts AES key
//      * - Envelope: [4-byte BE len][encAesKey][iv][ciphertext]
//      * Returns Base64-encoded envelope string.
//      */
//     public String encrypt(String plainText) throws Exception {
//         if (plainText == null)
//             throw new IllegalArgumentException("plainText == null");
//         if (!initialized.get())
//             ensureKeysInitialized();

//         RSAPublicKey pub = this.publicKey;
//         if (pub == null)
//             throw new IllegalStateException("publicKey not initialized");

//         // 1) generate ephemeral AES key
//         KeyGenerator kg = KeyGenerator.getInstance("AES");
//         kg.init(AES_KEY_BITS, SECURE_RANDOM);
//         SecretKey ephemeralAesKey = kg.generateKey();
//         byte[] aesKeyBytes = ephemeralAesKey.getEncoded();

//         // 2) AES-GCM encrypt
//         byte[] iv = new byte[GCM_IV_BYTES];
//         SECURE_RANDOM.nextBytes(iv);

//         Cipher aesCipher = Cipher.getInstance(CIPHER_ALGORITHM);
//         GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_BITS, iv);
//         aesCipher.init(Cipher.ENCRYPT_MODE, ephemeralAesKey, gcmSpec);
//         byte[] plaintextBytes = plainText.getBytes(StandardCharsets.UTF_8);
//         byte[] ciphertext = aesCipher.doFinal(plaintextBytes);

//         // 3) RSA-OAEP encrypt AES key
//         byte[] encAesKey = null;
//         try {
//             Cipher rsaCipher = Cipher.getInstance(RSA_OAEP_TRANSFORMATION);
//             OAEPParameterSpec oaepSpec = new OAEPParameterSpec(
//                     "SHA-256",
//                     "MGF1",
//                     MGF1ParameterSpec.SHA256,
//                     PSource.PSpecified.DEFAULT);
//             rsaCipher.init(Cipher.ENCRYPT_MODE, pub, oaepSpec);
//             encAesKey = rsaCipher.doFinal(aesKeyBytes);

//             // 4) assemble envelope: [4-byte len][encAesKey][iv][ciphertext]
//             int encKeyLen = encAesKey.length;
//             ByteBuffer bb = ByteBuffer.allocate(4 + encKeyLen + iv.length + ciphertext.length);
//             bb.putInt(encKeyLen);
//             bb.put(encAesKey);
//             bb.put(iv);
//             bb.put(ciphertext);

//             return Base64.getEncoder().encodeToString(bb.array());
//         } finally {
//             // zero sensitive data
//             if (aesKeyBytes != null)
//                 Arrays.fill(aesKeyBytes, (byte) 0);
//         }
//     }

//     /**
//      * Decrypts a Base64 envelope produced by encrypt(...).
//      * Returns UTF-8 plaintext string.
//      */
//     public String decrypt(String base64Envelope) throws Exception {
//         if (base64Envelope == null)
//             throw new IllegalArgumentException("base64Envelope == null");
//         if (!initialized.get())
//             ensureKeysInitialized();

//         RSAPrivateKey priv = this.privateKey;
//         if (priv == null)
//             throw new IllegalStateException("privateKey not initialized");

//         byte[] envelope = Base64.getDecoder().decode(base64Envelope);
//         ByteBuffer bb = ByteBuffer.wrap(envelope);

//         if (bb.remaining() < 4)
//             throw new IllegalArgumentException("Invalid envelope: too short");
//         int encKeyLen = bb.getInt();
//         if (encKeyLen <= 0 || encKeyLen > bb.remaining())
//             throw new IllegalArgumentException("Invalid encKeyLen");

//         byte[] encAesKey = new byte[encKeyLen];
//         bb.get(encAesKey);

//         byte[] iv = new byte[GCM_IV_BYTES];
//         bb.get(iv);

//         byte[] cipherBytes = new byte[bb.remaining()];
//         bb.get(cipherBytes);

//         byte[] aesKeyBytes = null;
//         try {
//             Cipher rsaCipher = Cipher.getInstance(RSA_OAEP_TRANSFORMATION);
//             OAEPParameterSpec oaepSpec = new OAEPParameterSpec(
//                     "SHA-256",
//                     "MGF1",
//                     MGF1ParameterSpec.SHA256,
//                     PSource.PSpecified.DEFAULT);
//             rsaCipher.init(Cipher.DECRYPT_MODE, priv, oaepSpec);
//             aesKeyBytes = rsaCipher.doFinal(encAesKey);

//             SecretKey aesKey = new SecretKeySpec(aesKeyBytes, "AES");

//             Cipher aesCipher = Cipher.getInstance(CIPHER_ALGORITHM);
//             GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_BITS, iv);
//             aesCipher.init(Cipher.DECRYPT_MODE, aesKey, gcmSpec);
//             byte[] plain = aesCipher.doFinal(cipherBytes);
//             return new String(plain, StandardCharsets.UTF_8);
//         } finally {
//             if (aesKeyBytes != null)
//                 Arrays.fill(aesKeyBytes, (byte) 0);
//         }
//     }

//     // -----------------------------
//     // PEM helpers (PKCS#8 / X.509)
//     // -----------------------------
//     private static byte[] readPemContent(Path pemPath) throws IOException {
//         String pem = Files.readString(pemPath, StandardCharsets.US_ASCII);
//         StringBuilder sb = new StringBuilder();
//         for (String line : pem.split("\\r?\\n")) {
//             if (line.startsWith("-----"))
//                 continue;
//             sb.append(line.trim());
//         }
//         return Base64.getDecoder().decode(sb.toString());
//     }

//     private static String chunk64(String b64) {
//         StringBuilder sb = new StringBuilder();
//         final int WIDTH = 64;
//         for (int i = 0; i < b64.length(); i += WIDTH) {
//             int end = Math.min(i + WIDTH, b64.length());
//             sb.append(b64, i, end).append('\n');
//         }
//         return sb.toString();
//     }

//     private static void savePublicKeyPem(PublicKey pub, Path path) throws IOException {
//         String b64 = Base64.getEncoder().encodeToString(pub.getEncoded());
//         String pem = "-----BEGIN PUBLIC KEY-----\n" + chunk64(b64) + "-----END PUBLIC KEY-----\n";
//         Files.writeString(path, pem, StandardCharsets.US_ASCII, StandardOpenOption.CREATE,
//                 StandardOpenOption.TRUNCATE_EXISTING);
//     }

//     private static void savePrivateKeyPem(PrivateKey pk, Path path) throws IOException {
//         String b64 = Base64.getEncoder().encodeToString(pk.getEncoded());
//         String pem = "-----BEGIN PRIVATE KEY-----\n" + chunk64(b64) + "-----END PRIVATE KEY-----\n";
//         Files.writeString(path, pem, StandardCharsets.US_ASCII, StandardOpenOption.CREATE,
//                 StandardOpenOption.TRUNCATE_EXISTING);
//     }

//     private static RSAPublicKey loadPublicKeyFromPem(Path pemPath) throws Exception {
//         byte[] bytes = readPemContent(pemPath);
//         X509EncodedKeySpec spec = new X509EncodedKeySpec(bytes);
//         KeyFactory kf = KeyFactory.getInstance(RSA_ALGORITHM);
//         return (RSAPublicKey) kf.generatePublic(spec);
//     }

//     private static RSAPrivateKey loadPrivateKeyFromPem(Path pemPath) throws Exception {
//         byte[] bytes = readPemContent(pemPath);
//         PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(bytes);
//         KeyFactory kf = KeyFactory.getInstance(RSA_ALGORITHM);
//         return (RSAPrivateKey) kf.generatePrivate(spec);
//     }

//     // -----------------------------
//     // PKCS12 keystore helpers
//     // -----------------------------
//     public synchronized void saveToPKCS12(Path pkcs12Path, String alias, char[] keystorePassword) throws Exception {
//         if (publicKey == null || privateKey == null)
//             throw new IllegalStateException("Keys not initialized");
//         KeyStore ks = KeyStore.getInstance("PKCS12");
//         ks.load(null, null);

//         // generate a simple self-signed cert for keystore storage using the
//         // public/private pair
//         // NOTE: This uses a simple placeholder certificate creation via
//         // CertificateFactory from public key bytes.
//         // For production you should replace with a proper X.509 certificate (bcpkix
//         // recommended).
//         Certificate cert = generateSelfSignedCert(publicKey, privateKey);

//         ks.setKeyEntry(alias, privateKey, keystorePassword, new Certificate[] { cert });
//         try (OutputStream os = Files.newOutputStream(pkcs12Path, StandardOpenOption.CREATE,
//                 StandardOpenOption.TRUNCATE_EXISTING)) {
//             ks.store(os, keystorePassword);
//         }
//     }

//     public synchronized void loadFromPKCS12(Path pkcs12Path, String alias, char[] keystorePassword) throws Exception {
//         KeyStore ks = KeyStore.getInstance("PKCS12");
//         try (InputStream is = Files.newInputStream(pkcs12Path)) {
//             ks.load(is, keystorePassword);
//         }
//         if (!ks.containsAlias(alias))
//             throw new IllegalArgumentException("Alias not found in keystore: " + alias);

//         Key key = ks.getKey(alias, keystorePassword);
//         if (!(key instanceof PrivateKey))
//             throw new IllegalArgumentException("Alias does not refer to a private key");
//         Certificate cert = ks.getCertificate(alias);
//         PublicKey pub = cert.getPublicKey();

//         this.privateKey = (RSAPrivateKey) key;
//         this.publicKey = (RSAPublicKey) pub;
//     }

//     // Simple self-signed certificate generator (placeholder).
//     // NOTE: This method provides a minimal X.509 Certificate for keystore storage
//     // convenience.
//     // For production, use a real X.509 certificate (CA-signed or proper self-signed
//     // using BouncyCastle).
//     private static Certificate generateSelfSignedCert(PublicKey publicKey, PrivateKey privateKey) throws Exception {
//         Security.addProvider(new org.bouncycastle.jce.provider.BouncyCastleProvider());

//         X500Name issuer = new X500Name("CN=Hybrid-Key");
//         BigInteger serial = BigInteger.valueOf(System.currentTimeMillis());
//         Date notBefore = new Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000);
//         Date notAfter = new Date(System.currentTimeMillis() + 365L * 24 * 60 * 60 * 1000);

//         SubjectPublicKeyInfo subPubKeyInfo = SubjectPublicKeyInfo.getInstance(publicKey.getEncoded());

//         X509v3CertificateBuilder certBuilder = new X509v3CertificateBuilder(
//                 issuer,
//                 serial,
//                 notBefore,
//                 notAfter,
//                 issuer,
//                 subPubKeyInfo);

//         ContentSigner signer = new JcaContentSignerBuilder("SHA256withRSA")
//                 .build(privateKey);

//         X509CertificateHolder certHolder = certBuilder.build(signer);

//         return new JcaX509CertificateConverter()
//                 .setProvider("BC")
//                 .getCertificate(certHolder);
//     }

//     // -----------------------------
//     // Utility: export / import PEM wrappers
//     // -----------------------------
//     public void exportPublicKeyPem(Path out) throws IOException {
//         if (publicKey == null)
//             throw new IllegalStateException("public key not initialized");
//         savePublicKeyPem(publicKey, out);
//     }

//     public void exportPrivateKeyPem(Path out) throws IOException {
//         if (privateKey == null)
//             throw new IllegalStateException("private key not initialized");
//         savePrivateKeyPem(privateKey, out);
//         setRestrictedFilePermissions(out);
//     }

//     public void importPublicKeyPem(Path in) throws Exception {
//         this.publicKey = loadPublicKeyFromPem(in);
//     }

//     public void importPrivateKeyPem(Path in) throws Exception {
//         this.privateKey = loadPrivateKeyFromPem(in);
//     }

//     // Attempt to set strict file permissions on POSIX systems (600 for private
//     // keys)
//     private static void setRestrictedFilePermissions(Path path) {
//         try {
//             // Only attempt on POSIX file systems
//             if (Files.getFileStore(path).supportsFileAttributeView("posix")) {
//                 Set<PosixFilePermission> perms = EnumSet.of(PosixFilePermission.OWNER_READ,
//                         PosixFilePermission.OWNER_WRITE);
//                 Files.setPosixFilePermissions(path, perms);
//             }
//         } catch (Exception e) {
//             // non-fatal; log and continue (Windows doesn't support this)
//             System.err.println("Warning: unable to restrict file permissions for " + path + ": " + e.getMessage());
//         }
//     }
// }