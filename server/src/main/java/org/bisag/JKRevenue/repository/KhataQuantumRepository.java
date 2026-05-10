package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.bisag.JKRevenue.models.KhataQuantum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface KhataQuantumRepository
        extends JpaRepository<KhataQuantum, Long> {

    Optional<KhataQuantum>
    findByOwnerCultivatorIdAndVillageIdAndKhewatIdAndKhataId(
            Long ownerCultivatorId,
            Long villageId,
            String khewatId,
            String khataId
    );

    void deleteByIdIn(Iterable<Long> ids);

    List<KhataQuantum> findByVillageIdAndKhewatIdAndKhataId(
            Long villageId,
            String khewatId,
            String khataId
    );

    @Query(value = """
        SELECT
            kq.id AS quantumId,

            ocm.id AS id,
            ocm.name,
            ocm.relation,
            ocm.other_relation AS otherRelation,
            ocm.parentage,
            ocm.caste_id AS casteId,
            ocm.address,

            kq.district_id AS districtId,
            kq.tehsil_id AS tehsilId,
            kq.village_id AS villageId,

            kq.khewat_id AS khewatId,
            kq.khata_id AS khataId,

            kq.share,

            kq.area_kanal AS areaKanal,
            kq.area_marla AS areaMarla,
            kq.marabba_foot AS marabbaFoot,

            kq.land_type AS landType,
            kq.land_subtype AS landSubType

        FROM khata_quantum kq

        LEFT JOIN owner_cultivator_master ocm
            ON ocm.id = kq.owner_cultivator_id

        WHERE kq.village_id = :villageId

        AND (
            :khewatId IS NULL
            OR kq.khewat_id = :khewatId
        )

        AND (
            :khataId IS NULL
            OR kq.khata_id = :khataId
        )
        """, nativeQuery = true)
    List<Map<String, Object>> getCultivators(
            Long villageId,
            String khewatId,
            String khataId
    );
}