package org.bisag.JKRevenue.models;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "applications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Application {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String candidateType;

    private String name;

    private String email;

    private String mobile;

    private LocalDate dob;

    private String parentName;

    private String photoPath;

    private String signaturePath;

    private String marksheetPath;

    private String experience;

    private String experienceDocPath;

    private String departmentNocPath;

    private String strengthOrderPath;

    private String category;

    private Boolean ews;

    private Boolean ph;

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

    private Boolean sameAsCurrent;

    private Boolean declaration;

    private String status;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EducationDetail> education;

    @PrePersist
    public void prePersist() {
        if (status == null) {
            status = "Pending";
        }
    }
}
