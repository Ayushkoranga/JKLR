package org.bisag.JKRevenue.models.enums.Notification;

public enum AudienceType {
    ALL,
    PUBLIC,             // For anonymous or general users
    USER,               // Specific users
    DISTRICT,           // e.g., "district_001"
    TEHSIL,             // e.g., "tehsil_123"
    VILLAGE             // e.g., "village_456"
}