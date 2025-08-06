package org.bisag.JKRevenue.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "jk_tehsil")
public class TehsilMaster {
  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequence")
  @SequenceGenerator(name = "sequence", sequenceName = "jk_tehsil_id_seq", allocationSize = 1)
  @Column(name = "teh_id", columnDefinition = "numeric")
  private Long tehId;
  @Column(name = "teh_name_e", columnDefinition = "character varying(50)")
  private String tehNameE;
  @Column(name = "teh_name_u", columnDefinition = "character varying(50)")
  private String tehNameU;
  @Column(name = "teh_name_h", columnDefinition = "character varying(50)")
  private String tehNameH;
  @Column(name = "teh_code", columnDefinition = "character varying(255)")
  private String tehCode;
  @Column(name = "dist_id", columnDefinition = "numeric")
  private Long distId;

}