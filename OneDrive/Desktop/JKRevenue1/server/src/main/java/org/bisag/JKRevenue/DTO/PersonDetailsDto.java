package org.bisag.JKRevenue.DTO;

import lombok.Data;

@Data
public class PersonDetailsDto {

    private Long id;

    private String name;

    private String relation;

    private String otherRelation;

    private String parentage;

    private Long casteId;

    private String address;
}