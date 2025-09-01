package org.bisag.JKRevenue.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.enums.MutationStatus;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatDetail;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatKhata;
import org.bisag.JKRevenue.models.mutation.BacklogMutation;
import org.bisag.JKRevenue.repository.JmKhasraDetailRepository;
import org.bisag.JKRevenue.repository.JmKhewatDetailRepository;
import org.bisag.JKRevenue.repository.JmKhewatKhataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;

@Service
public class JmKhewatKhataService {

    @Autowired
    JmKhewatKhataRepository khewatKhataRepository;

    @Autowired
    JmKhewatKhataRepository jmKhewatKhataRepository;

    @Autowired
    JmKhewatDetailRepository jmKhewatDetailRepository;

    public JmKhewatKhata findByKhKhataId(String khataId) {
        try {
            // get all districts from the database
            JmKhewatKhata khewatKhata = khewatKhataRepository.findByKhKhataId(khataId);
            return khewatKhata;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting districts");
        }
    }

    public List<JmKhewatKhata> findAllByKhewatId(String khewatId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'findAllByKhewatId'");
    }

    public List<Map<String, Object>> getKhataByKhewatByVillage(Long villageID, String khewatId) {
        try {
            List<Map<String, Object>> khataDtls = jmKhewatKhataRepository.getKhewatByVillage(villageID, khewatId);
            return khataDtls;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error getting Khata");
        }
    }

    public Map<String, String> insertKhewatKhataRecord(JsonNode json, User user) {
        Map<String, String> khKhataMap = new HashMap<>();

        try {
            JsonNode khKhataNode = json.path("mutation");

            String khewatPeriod = jmKhewatDetailRepository.findKhewatPeriodByKhewatIdAndVillageId(
                    khKhataNode.path("old_khewat_id").asText(),
                    new BigDecimal(khKhataNode.path("village_id").asText("0"))).get(0).getKhewatPeriod();

            JmKhewatKhata jmKhewatKhata = JmKhewatKhata.builder()
                    .khewatId(khKhataNode.path("old_khewat_id").asText())
                    .khataNo(khKhataNode.path("new_khata_no").asText())
                    .oldKhataNo(khKhataNode.path("old_khata_no").asText())
                    .kastStr(khKhataNode.path("owner_name").asText())
                    .createBy(user.getId().toString())
                    .createDate(null)
                    .updateBy(user.getId().toString())
                    .khewatPeriod(khewatPeriod)
                    .villageId(new BigDecimal(khKhataNode.path("village_id").asText("0")))
                    .build();

            jmKhewatKhataRepository.save(jmKhewatKhata);

            khKhataMap.put("statusCode", "1");
            khKhataMap.put("newKhKhataId", jmKhewatKhata.getKhKhataId());
            khKhataMap.put("message", "Khata Created Successfully!");

        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error saving khewat khata: " + ex.getMessage(), ex);
        }

        return khKhataMap;
    }

}
