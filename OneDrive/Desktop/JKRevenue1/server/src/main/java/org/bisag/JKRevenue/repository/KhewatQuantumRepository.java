package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.bisag.JKRevenue.models.KhewatQuantum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface KhewatQuantumRepository extends JpaRepository<KhewatQuantum, Long> {

    Optional<KhewatQuantum> findByOwnerCultivatorIdAndVillageIdAndKhewatId(
            Long ownerCultivatorId,
            Long villageId,
            String khewatId);

    void deleteByIdIn(Iterable<Long> ids);

    List<KhewatQuantum> findByVillageIdAndKhewatId(Long villageId, String khewatId);

    // @Query(value = """
    // SELECT
    // kq.id AS quantumId,

    // ocm.id AS id,
    // ocm.name,
    // ocm.relation,
    // ocm.other_relation AS otherRelation,
    // ocm.parentage,
    // ocm.caste_id AS casteId,
    // ocm.address,

    // kq.district_id AS districtId,
    // kq.tehsil_id AS tehsilId,
    // kq.village_id AS villageId,
    // kq.khewat_id AS khewatId,

    // kq.area_kanal AS areaKanal,
    // kq.area_marla AS areaMarla,
    // kq.marabba_foot AS marabbaFoot,

    // kq.land_type AS landType,
    // kq.land_subtype AS landSubType

    // FROM khewat_quantum kq

    // LEFT JOIN owner_cultivator_master ocm
    // ON ocm.id = kq.owner_cultivator_id

    // WHERE kq.village_id = :villageId

    // AND (
    // :khewatId IS NULL
    // OR kq.khewat_id = :khewatId
    // )
    // """, nativeQuery = true)
    // List<Map<String, Object>> getOwners(
    // Long villageId,
    // String khewatId
    // );

    @Query(value = """
                SELECT
                kq.id AS quantumId,
                ocm.id AS id,
                ocm.name,
                ocm.relation,
                ocm.other_relation AS otherRelation,
                ocm.parentage,
                ocm.caste_id AS casteId,
                jkqaom.qaom_name_e AS casteName,
                ocm.address AS address,
                kq.district_id AS districtId,
                kq.tehsil_id AS tehsilId,
                kq.village_id AS villageId,
                kq.khewat_id AS khewatId,
                jmkhewatdetail.khewat_no AS khewatNo,
                kq.area_kanal AS areaKanal,
                kq.area_marla AS areaMarla,
                kq.marabba_foot AS marabbaFoot,
                kq.land_type AS landType,
                landtype.land_type_name AS landTypeName,
                kq.land_subtype AS landSubType,
                landsubtype.land_sub_type_name AS landSubTypeName
            FROM khewat_quantum kq
            LEFT JOIN owner_cultivator_master ocm ON ocm.id = kq.owner_cultivator_id
            LEFT JOIN jk_qaom jkqaom ON jkqaom.qaom_id = CAST(ocm.caste_id AS TEXT)
            LEFT JOIN jm_khewat_detail jmkhewatdetail ON jmkhewatdetail.khewat_id = kq.khewat_id
            LEFT JOIN land_type landtype ON landtype.id = kq.land_type
            LEFT JOIN land_sub_type landsubtype ON landsubtype.id = kq.land_subtype
            WHERE kq.village_id = :villageId
            AND (
                :khewatId IS NULL
                OR kq.khewat_id = :khewatId
            )
            AND (
                :isView = false
                OR NOT EXISTS (
                    SELECT 1 FROM jm_khasra_detail kd
                    WHERE kd.village_id = kq.village_id
                    AND kd.khewat_id = kq.khewat_id
                    AND kd.modification_status = 'DRAFT'
                )
            )
            """, nativeQuery = true)
    List<Map<String, Object>> getOwners(
            @org.springframework.data.repository.query.Param("villageId") Long villageId,
            @org.springframework.data.repository.query.Param("khewatId") String khewatId,
            @org.springframework.data.repository.query.Param("currentUser") String currentUser,
            @org.springframework.data.repository.query.Param("isView") boolean isView);
}
