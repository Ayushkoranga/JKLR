package org.bisag.JKRevenue.models.jamabandi;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "jm_mutation_detail")
public class JmMutationDetail {

    @Id
    @Column(name = "mutdtl_id", length = 15, nullable = false)
    private String mutdtlId;

    @Column(name = "khasra_id", length = 15)
    private String khasraId;

    @Column(name = "mut_no", length = 200)
    private String mutNo;

    @Column(name = "mut_type", length = 10)
    private String mutType;

}
