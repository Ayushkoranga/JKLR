package org.bisag.JKRevenue.services;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.jamabandi.JmKhewatDetail;
import org.bisag.JKRevenue.repository.JmKhasraDetailRepository;
import org.bisag.JKRevenue.repository.JmKhewatDetailRepository;
import org.bisag.JKRevenue.repository.JmKhewatKhataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class JmKhewatDetailService {

    @Autowired
    JmKhewatDetailRepository jmKhewatDetailRepository;

    @Autowired
    JmKhewatKhataRepository jmKhewatKhataRepository;

    @Autowired
    JmKhasraDetailRepository jmKhasraDetailRepository;

    public JmKhewatDetail findByKhewatId(String khewatId) {
        try {
            // get all districts from the database
            JmKhewatDetail khewatData = jmKhewatDetailRepository.findByKhewatId(khewatId);
            return khewatData;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting districts");
        }
    }

    public List<Map<String, Object>> getKhewatByVillage(Long villageID) {
        try {
            List<Map<String, Object>> khewatDtls = jmKhewatDetailRepository.getKhewatByVillage(villageID);
            return khewatDtls;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error getting Tehsil");
        }
    }

   
    public List<Map<String, Object>> getKhewatdataByKhewatId(Long villageId,String khewatId) {
        try {
            List<Map<String, Object>> khataDtls = jmKhewatDetailRepository.getKhewatDataByKhewatId(villageId, khewatId);
            return khataDtls;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error getting Khata");
        }
    }


    // public List<KhewatDto> getPaginatedJamabandi(JsonNode json) {

    // int page = json.has("page") ? json.get("page").asInt() : 0;
    // int size = json.has("size") ? json.get("size").asInt() : 10;
    // int draw = json.has("draw") ? json.get("draw").asInt() : 1;
    // String search = json.has("search") ? json.get("search").asText() : "";
    // // String status = json.has("status") ? json.get("status").asText() : "";
    // // String khasraId = json.get("khasraId").asText();
    // Long villId= 3006L;
    // String sortDirection = json.get("sortDirection").asText();
    // String sortField = json.get("sortField").asText();
    // PageRequest pageable = PageRequest.of(page, size,
    // Sort.by(Sort.Direction.fromString(sortDirection), sortField));
    // // List<Object[]> rows =
    // jmKhewatDetailRepository.findAllFlatJamabandi(search, villId, pageable);
    // // List<Object[]> rows =
    // jmKhewatDetailRepository.findAllFlatJamabandi(villId);

    // List<JmKhewatDetail> khewats =
    // jmKhewatDetailRepository.findAllByVillageId(villId);

    // List<KhewatDto> result = new ArrayList<>();

    // for (JmKhewatDetail kh : khewats) {
    // KhewatDto khewatDto = new KhewatDto();
    // khewatDto.setKhewatNo(kh.getKhewatNo());
    // khewatDto.setOldKhewatNo(kh.getOldKhewatNo());
    // khewatDto.setOwnerStr(kh.getOwnerStr());
    // khewatDto.setTarafPattiNm(kh.getTarafPattiNm());

    // // Fetch khatas for this khewat
    // List<JmKhewatKhata> khatas =
    // jmKhewatKhataRepository.findAllByKhewatId(kh.getKhewatId());
    // for (JmKhewatKhata kha : khatas) {
    // KhataDto khataDto = new KhataDto();
    // khataDto.setKhataNo(kha.getKhataNo());
    // khataDto.setKastStr(kha.getKastStr());

    // // Fetch khasras for this khata
    // List<JmKhasraDetail> khasras =
    // jmKhasraDetailRepository.findAllByKhKhataId(kha.getKhKhataId());
    // for (JmKhasraDetail khas : khasras) {

    // // System.out.println("khasraId "+khas.getKhasraId()+" khasra_no
    // "+khas.getKhasraNo());

    // KhasraDto khasraDto = new KhasraDto();
    // khasraDto.setKhasraNo(khas.getKhasraNo());
    // khasraDto.setOldKhasraNo(khas.getOldKhasraNo());
    // khasraDto.setKhetName(khas.getKhetName());
    // khasraDto.setAreaKanal(khas.getAreaKanal());
    // khasraDto.setAreaMarla(khas.getAreaMarla());

    // khataDto.getKhasras().add(khasraDto);
    // }
    // khewatDto.getKhatas().add(khataDto);
    // }
    // result.add(khewatDto);
    // }

    // return result;

    // }
}
