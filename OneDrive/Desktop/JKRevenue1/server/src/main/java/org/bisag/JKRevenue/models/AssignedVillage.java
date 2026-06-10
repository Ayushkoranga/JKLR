package org.bisag.JKRevenue.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "assigned_villages", uniqueConstraints = @UniqueConstraint(columnNames = { "user_id", "village_id" }))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class AssignedVillage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "village_id", nullable = false)
    private Long villageId;
}
