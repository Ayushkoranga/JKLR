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
        String jsonString = mapper.writer().writeValueAsString(obj);
        return crypto.encrypt(jsonString);
    }

    static {
        mapper.findAndRegisterModules();
    }

    public static <T> T deserialize(Class<T> tDotClass, String str) throws Exception {
        // ObjectMapper mapper = new ObjectMapper();
        // str = mapper.readValue(str, String.class);
        String decryptedString = crypto.decrypt(str);
        if (decryptedString == null) {
            throw new BadRequestException("Could not read request data");
        }
        // System.out.println(decryptedString);
        return mapper.readerFor(tDotClass).readValue(decryptedString);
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
