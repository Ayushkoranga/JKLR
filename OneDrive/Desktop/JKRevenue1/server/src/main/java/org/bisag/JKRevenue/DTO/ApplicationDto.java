package org.bisag.JKRevenue.DTO;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class ApplicationDto {
    private String candidateType;
    private String name;
    private String email;
    private String mobile;
    private LocalDate dob;
    private String parentName;
    private String address;
    private String state;
    private String district;
    private String city;
    private String pincode;
    private String permanentAddress;
    private String permanentState;
    private String permanentDistrict;
    private String permanentCity;
    private String permanentPincode;
    private String altMobile;
    private String category;
    private Boolean ews;
    private Boolean ph;
    private Boolean declaration;
    private Boolean sameAsCurrent;
    private String experience;

    private List<EducationDetailDto> education;
}