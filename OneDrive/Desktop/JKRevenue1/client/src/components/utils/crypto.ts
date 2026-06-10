import publicKeyPem from "@/keys/publicA.txt?raw";
import privateKeyPem from "@/keys/privateB.txt?raw";

function pemToArrayBuffer(pem: string): ArrayBuffer {
  const b64 = pem.replace(/-----.*?-----/g, "").replace(/\s+/g, "");
  const binary = atob(b64);
  const bytes = new Uint8Array(binary.length);
  for (let i = 0; i < binary.length; i++) bytes[i] = binary.charCodeAt(i);
  return bytes.buffer;
}

function arrayBufferToBase64(buffer: Uint8Array): string {
  let binary = "";
  for (let i = 0; i < buffer.length; i++) {
    binary += String.fromCharCode(buffer[i]);
  }
  return btoa(binary);
}

export async function e(plainText: string | object): Promise<string> {
  // Convert PEM → CryptoKey
  const publicKey = await crypto.subtle.importKey(
    "spki",
    pemToArrayBuffer(publicKeyPem),
    {
      name: "RSA-OAEP",
      hash: "SHA-256",
    },
    false,
    ["encrypt"]
  );

  // 1. Generate AES-GCM key
  const aesKey = await crypto.subtle.generateKey(
    { name: "AES-GCM", length: 256 },
    true,
    ["encrypt"]
  );

  // Export AES key bytes
  const aesKeyBytes = new Uint8Array(
    await crypto.subtle.exportKey("raw", aesKey)
  );

  // 2. Generate random IV (12 bytes)
  const iv = crypto.getRandomValues(new Uint8Array(12));

  // 3. AES-GCM encrypt plaintext
  const ciphertext = new Uint8Array(
    await crypto.subtle.encrypt(
      { name: "AES-GCM", iv },
      aesKey,
      new TextEncoder().encode(
        typeof plainText === "string" ? plainText : JSON.stringify(plainText)
      )
    )
  );

  // 4. Encrypt AES key using RSA-OAEP SHA-256
  const encryptedAesKey = new Uint8Array(
    await crypto.subtle.encrypt({ name: "RSA-OAEP" }, publicKey, aesKeyBytes)
  );

  // 5. Build final byte array:
  // [4 bytes keyLength][encryptedKey][iv][ciphertext]

  const keyLength = encryptedAesKey.length;
  const buffer = new Uint8Array(4 + keyLength + iv.length + ciphertext.length);

  // write 4-byte key length (big endian)
  buffer[0] = (keyLength >>> 24) & 0xff;
  buffer[1] = (keyLength >>> 16) & 0xff;
  buffer[2] = (keyLength >>> 8) & 0xff;
  buffer[3] = keyLength & 0xff;

  buffer.set(encryptedAesKey, 4);
  buffer.set(iv, 4 + keyLength);
  buffer.set(ciphertext, 4 + keyLength + iv.length);

  // 6. Base64 encode final result
  return arrayBufferToBase64(buffer);
}

function base64ToUint8(b64: string): Uint8Array {
  const binary = atob(b64);
  const bytes = new Uint8Array(binary.length);
  for (let i = 0; i < binary.length; i++) bytes[i] = binary.charCodeAt(i);
  return bytes;
}

export async function d(base64Envelope: string): Promise<string> {
  const envelope = base64ToUint8(base64Envelope);
  let offset = 0;

  // 1. Read encrypted AES key length
  const encKeyLen =
    (envelope[offset] << 24) |
    (envelope[offset + 1] << 16) |
    (envelope[offset + 2] << 8) |
    envelope[offset + 3];
  offset += 4;

  // 2. Extract encrypted AES key
  const encAesKey = envelope.slice(offset, offset + encKeyLen);
  offset += encKeyLen;

  // 3. Extract IV (12 bytes)
  const iv = envelope.slice(offset, offset + 12);
  offset += 12;

  // 4. Extract ciphertext + tag
  const cipherAndTag = envelope.slice(offset);

  // AES-GCM expects ciphertext + tag as one chunk
  const ciphertextWithTag = cipherAndTag;

  // --- RSA-OAEP decrypt AES key ---
  const privateKey = await crypto.subtle.importKey(
    "pkcs8",
    pemToArrayBuffer(privateKeyPem),
    {
      name: "RSA-OAEP",
      hash: "SHA-256",
    },
    false,
    ["decrypt"]
  );

  const rawAesKey = await crypto.subtle.decrypt(
    { name: "RSA-OAEP" },
    privateKey,
    encAesKey
  );

  // Import AES key
  const aesKey = await crypto.subtle.importKey(
    "raw",
    rawAesKey,
    "AES-GCM",
    false,
    ["decrypt"]
  );

  // --- AES-GCM decrypt ---
  const decryptedBuffer = await crypto.subtle.decrypt(
    {
      name: "AES-GCM",
      iv,
      // WebCrypto automatically extracts last 16 bytes as tag
    },
    aesKey,
    ciphertextWithTag
  );

  return new TextDecoder().decode(decryptedBuffer);
}
