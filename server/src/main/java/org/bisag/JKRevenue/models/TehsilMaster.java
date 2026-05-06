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
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long tehId;
  @Column(name = "teh_name_e", columnDefinition = "character varying(50)")
  private String tehNameE;
  @Column(name = "teh_name_u", columnDefinition = "character varying(50)")
  private String tehNameU;
  @Column(name = "teh_name_h", columnDefinition = "character varying(50)")
  private String tehNameH;
  private String tehCode;
  private Long distId;
  @Column(name="is_locked")
  private boolean isLocked;

  @Column(name="status")
  private String status;

}