package org.bisag.JKRevenue.models.jamabandi;

import org.bisag.JKRevenue.common.GenerateId;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Builder
@GenerateId(prefix = "DI000000", idField = "mutdtlId", idDb = "mutdtl_id", table = "jm_mutation_detail" , sequence = "jm_mutation_detail_seq")
@EntityListeners(org.bisag.JKRevenue.common.EntityIdListener.class)
@Table(name = "jm_mutation_detail")
public class JmMutationDetail {

    @Id
    @Column(name = "mutdtl_id", length = 20, nullable = false)
    private String mutdtlId;

    @Column(name = "khasra_id", length = 20)
    private String khasraId;

    @Column(name = "mut_no", length = 200)
    private String mutNo;

    @Column(name = "mut_type", length = 10)
    private String mutType;

}
