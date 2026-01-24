package org.bisag.JKRevenue.models;

import java.util.Date;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "addition_deletion_updation_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdditionDeletionLogs {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private String username;
    private String email;
    private String name;
    private String mobile;

    private String actionType; 
    private String module;       
    private String description; 

    private Long villageId;
    private String khewatId;
    private String khataId;
    private String khasraId;

    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt = new Date();
}