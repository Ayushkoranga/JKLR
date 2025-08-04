package org.bisag.JKRevenue.controllers;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VerifyOtpRequest {
    private String mobile;
    private String otp;
}