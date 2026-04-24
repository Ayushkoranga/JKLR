package org.bisag.JKRevenue.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SsoTokenRequest {
    private String code;
    private String codeVerifier; // Required for PKCE
    private String clientId; // Required
    private String clientSecret; // Required for confidential client
}