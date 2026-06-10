package org.bisag.JKRevenue.payload.response;

import java.time.LocalDateTime;
import java.time.ZoneId;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.Getter;

@Getter
@JsonPropertyOrder({ "token", "generatedAt", "message" })
public class LoginResponse {

    private final String token;
    private final String message;
    @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss", timezone = "Asia/Kolkata")
    private final LocalDateTime generatedAt;

    public LoginResponse(String token, String message) {
        this.token = token;
        this.message = message;
        this.generatedAt = LocalDateTime.now(ZoneId.of("Asia/Kolkata"));
    }
}
