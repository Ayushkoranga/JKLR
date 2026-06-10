package org.bisag.JKRevenue.utils;

import java.util.List;

import org.apache.coyote.BadRequestException;
import org.bisag.JKRevenue.crypto.Crypto;
import org.bisag.JKRevenue.payload.request.SignupRequest;
import org.hibernate.type.descriptor.java.JavaType;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;

@Component
public class Json {
    public static final ObjectMapper mapper = new ObjectMapper();
    private static final Crypto crypto = new Crypto();

    public static String serialize(Object obj) throws Exception {
        long startSer = System.nanoTime();
        String jsonString = mapper.writer().writeValueAsString(obj);
        long endSer = System.nanoTime();
        System.out.println("[TIMING] JSON Serialization took " + (endSer - startSer) / 1_000_000.0 + " ms");

        long startEnc = System.nanoTime();
        String encrypted = crypto.encrypt(jsonString);
        long endEnc = System.nanoTime();
        System.out.println("[TIMING] Response Encryption took " + (endEnc - startEnc) / 1_000_000.0 + " ms");

        return encrypted;
    }

    static {
        mapper.findAndRegisterModules();
    }

    public static <T> T deserialize(Class<T> tDotClass, String str) throws Exception {
        // ObjectMapper mapper = new ObjectMapper();
        // str = mapper.readValue(str, String.class);
        long startDec = System.nanoTime();
        String decryptedString = crypto.decrypt(str);
        long endDec = System.nanoTime();
        System.out.println("[TIMING] Request Decryption took " + (endDec - startDec) / 1_000_000.0 + " ms");

        if (decryptedString == null) {
            throw new BadRequestException("Could not read request data");
        }
        
        long startMapping = System.nanoTime();
        T mappedObj = mapper.readerFor(tDotClass).readValue(decryptedString);
        long endMapping = System.nanoTime();
        System.out.println("[TIMING] DTO Mapping/Deserialization took " + (endMapping - startMapping) / 1_000_000.0 + " ms");

        return mappedObj;
    }

    public static <T> T deserializeForClient(Class<T> tDotClass, String str) throws Exception {
        // ObjectMapper mapper = new ObjectMapper();
        // str = mapper.readValue(str, String.class);
        String decryptedString = crypto.decryptFromClient(str);
        if (decryptedString == null) {
            throw new BadRequestException("Could not read request data");
        }
        // System.out.println(decryptedString);
        return mapper.readerFor(tDotClass).readValue(decryptedString);
    }

    public static <T> List<T> deserializeList(Class<T> clazz, String str) throws Exception {
        String decryptedString = crypto.decrypt(str);
        if (decryptedString == null) {
            throw new BadRequestException("Could not read request data");
        }

        CollectionType type = mapper.getTypeFactory().constructCollectionType(List.class, clazz);
        return mapper.readValue(decryptedString, type);
    }

}
