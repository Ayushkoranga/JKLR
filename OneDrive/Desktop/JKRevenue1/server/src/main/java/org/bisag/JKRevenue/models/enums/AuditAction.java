package org.bisag.JKRevenue.models.enums;

public enum AuditAction {
    LOGIN,
    LOGOUT,
    LOGIN_FAILED,
    READ,
    CREATE,
    UPDATE,
    DELETE,
    PASSWORD_CHANGE,
    ROLE_CHANGE,
    API_CALL,
    OTP_SENT,
    OTP_RESEND,
    OTP_VERIFIED,
    SSO_AUTH_SUCCESS,
    SSO_AUTH_FAILED,
    SSO_TOKEN_EXCHANGE,
    SSO_TOKEN_EXCHANGE_FAILED,
    SSO_USER_CONSENT
}
