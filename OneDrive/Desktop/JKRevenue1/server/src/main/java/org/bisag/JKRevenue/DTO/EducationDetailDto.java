package org.bisag.JKRevenue.DTO;

import lombok.Data;

@Data
public class EducationDetailDto {
    private String level;
    private String examination;
    private String board;
    private Integer yearOfPassing;
    private String subjects;
    private Double percentage;
    private String grade;
}