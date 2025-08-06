// package org.bisag.JKRevenue.models.jamabandi;

// import jakarta.persistence.*;
// import lombok.*;

// import java.math.BigDecimal;
// import java.time.LocalDateTime;

// @Data
// @NoArgsConstructor
// @AllArgsConstructor
// @Entity
// @Table(name = "jm_khasra_detail")
// public class JmKhasraDetail {

//     @Id
//     @Column(name = "khasra_id", nullable = false, length = 15)
//     private String khasraId;

//     @Column(name = "khewat_id", length = 15)
//     private String khewatId;

//     @Column(name = "kh_khata_id", length = 15)
//     private String khKhataId;

//     @Column(name = "khasra_no", length = 250)
//     private String khasraNo;

//     @Column(name = "old_khasra_no", length = 500)
//     private String oldKhasraNo;

//     @Column(name = "khet_name", length = 100)
//     private String khetName;

//     @Column(name = "area_kanal", precision = 38, scale = 0)
//     private BigDecimal areaKanal;

//     @Column(name = "area_marla", precision = 38, scale = 2)
//     private BigDecimal areaMarla;

//     // Stored as char(1) in Postgres, mapped to String in Java
//     @Column(name = "min_khasra", length = 1)
//     private String minKhasra;

//     @Column(name = "create_date", columnDefinition = "TIMESTAMP")
//     private LocalDateTime createDate;

//     @Column(name = "create_by", length = 10)
//     private String createBy;

//     @Column(name = "update_date", columnDefinition = "TIMESTAMP")
//     private LocalDateTime updateDate;

//     @Column(name = "update_by", length = 10)
//     private String updateBy;

//     @Column(name = "khewat_period", length = 9)
//     private String khewatPeriod;

//     @Column(name = "village_id", precision = 38, scale = 0)
//     private BigDecimal villageId;
// }
