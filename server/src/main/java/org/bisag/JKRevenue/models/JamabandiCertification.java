package org.bisag.JKRevenue.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table(name = "jamabandi_certification")
public class JamabandiCertification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "village_id")
    private Long villageId;

    @Column(name = "certified_by")
    private Long certifiedBy;

    @Column(name = "type", length = 50)
    private String type; // LOCK / FINAL

    @Column(name = "certificate", length=3000)
    private String certificate; // store JSON as String (or use JsonNode)

    @Column(name = "esign",length=3000)
    private String esign;

    @Column(name = "created_at")
    private Date createdAt;

    @Column(name = "tehsil_id")
    private Long tehsilId;

    @Column(name = "district_id")
    private Long districtId;
}