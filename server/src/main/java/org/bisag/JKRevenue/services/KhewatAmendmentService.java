package org.bisag.JKRevenue.services;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bisag.JKRevenue.DTO.CreateKhasraRequest;
import org.bisag.JKRevenue.DTO.CreateKhataRequest;
import org.bisag.JKRevenue.DTO.CreateKhewatRequest;
import org.bisag.JKRevenue.models.jamabandi.JmKhasraDetail;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatDetail;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatKhata;
import org.bisag.JKRevenue.repository.JmKhasraDetailRepository;
import org.bisag.JKRevenue.repository.JmKhewatDetailRepository;
import org.bisag.JKRevenue.repository.JmKhewatKhataRepository;
import org.springframework.stereotype.Service;

import org.bisag.JKRevenue.models.User;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class KhewatAmendmentService {
    

    JmKhewatDetailRepository jmKhewatDetailRepository;
    JmKhewatKhataRepository jmKhewatKhataRepository;
    JmKhasraDetailRepository jmKhasraDetailRepository;

    public JmKhewatDetail createKhewat(CreateKhewatRequest request, User user) {
        String maxKhewatId = jmKhewatDetailRepository.findMaxKhewatId();
        System.out.println("maxKhewatId: " + maxKhewatId);
        if (maxKhewatId == null || maxKhewatId.isBlank()) {
            maxKhewatId = "DI0000000000000";
        }
        String numericPart = maxKhewatId.substring(2); 
        long nextNumber = Long.parseLong(numericPart) + 1;
        String nextKhewatId = "DI" + String.format("%013d", nextNumber);
        System.out.println("nextKhewatId: " + nextKhewatId);

        String createdByUserId=user.getId().toString();
        
        JmKhewatDetail entity = new JmKhewatDetail();
        entity.setKhewatId(nextKhewatId);
        entity.setKhewatNo(request.getKhewatNo());
        entity.setOwnerStr(request.getOwnerStr());
        entity.setCreateDate(LocalDateTime.now());
        entity.setVillageId(request.getVillageId());
        entity.setCreateBy(createdByUserId);
        entity.setKhewatRemark(request.getKhewatRemark());
        entity.setTarafPattiNm(request.getTarafPattiNm());
        entity.setKhewatPeriod(request.getKhewatPeriod());
        return jmKhewatDetailRepository.save(entity);
    }


    public Map<String, Object> getKhewatByVillagePaginated(Long villageId, int pageIndex, int pageSize) {

        int offset = pageIndex * pageSize;

        List<Map<String, Object>> data = jmKhewatDetailRepository.getKhewatByVillagePaginated(villageId, pageSize, offset);
        long totalRows = jmKhewatDetailRepository.countKhewatByVillage(villageId);

        Map<String, Object> result = new HashMap<>();
        result.put("data", data);
        result.put("totalRows", totalRows);
        result.put("pageIndex", pageIndex);
        result.put("pageSize", pageSize);

        return result;
    }

    public Map<String, Object> getKhataByKhewatPaginated(Long villageId, String khewatId, int pageIndex, int pageSize) {

        int offset = pageIndex * pageSize;
        List<Map<String, Object>> data = jmKhewatKhataRepository.getKhataByKhewatPaginated(villageId, khewatId, pageSize, offset);
        Long totalRows = jmKhewatKhataRepository.countKhataByKhewat(villageId, khewatId);
        Map<String, Object> result = new HashMap<>();
        result.put("data", data);
        result.put("totalRows", totalRows);

        return result;
    }


    public Map<String, Object> getKhasraByKhataPaginated(
        Long villageId,
        String khewatId,
        String khataId,
        int pageIndex,
        int pageSize
    ) {
        int offset = pageIndex * pageSize;
        List<Map<String, Object>> data = jmKhasraDetailRepository.getKhasraByKhataPaginated(villageId, khewatId, khataId, pageSize, offset);
        Long totalRows = jmKhasraDetailRepository.countKhasraByKhata(villageId, khewatId, khataId);
        Map<String, Object> result = new HashMap<>();
        result.put("data", data);
        result.put("totalRows", totalRows);

        return result;
    }

    public JmKhewatKhata createKhata(CreateKhataRequest request, User user) {
        String maxKhataId = jmKhewatKhataRepository.findMaxKhataId();
        System.out.println("maxKhataId: " + maxKhataId);
        if (maxKhataId == null || maxKhataId.isBlank()) {
            maxKhataId = "DI0000000000000";
        }
        String numericPart = maxKhataId.substring(2);   
        long nextNumber = Long.parseLong(numericPart) + 1;
        String nextKhataId = "DI" + String.format("%013d", nextNumber);  
        System.out.println("nextKhataId: " + nextKhataId);

        String createdByUserId = user.getId().toString();

        JmKhewatKhata entity = new JmKhewatKhata();
        entity.setKhKhataId(nextKhataId);
        entity.setKhewatId(request.getKhewatId());
        entity.setVillageId(request.getVillageId());
        entity.setKhataNo(request.getKhataNo());
        entity.setKhataRemarks(request.getKhataRemarks());
        entity.setKastStr(request.getKastStr());   
        entity.setKhewatPeriod(request.getKhewatPeriod());
        entity.setCreateBy(createdByUserId);
        entity.setCreateDate(Timestamp.valueOf(LocalDateTime.now()));

        return jmKhewatKhataRepository.save(entity);
    }


    public JmKhasraDetail createKhasra(CreateKhasraRequest request, User user) {
    // Generate next khasraId - adjust prefix and padding as per your entity/table convention
    String maxKhasraId = jmKhasraDetailRepository.findMaxKhasraId();
    System.out.println("Current max khasraId: " + maxKhasraId);

    String prefix = "DI";           // ← Change to your actual prefix (check existing data!)
    int paddingLength = 13;         // Same as khewat (DI + 13 digits) or khata (SR + 13)

    if (maxKhasraId == null || maxKhasraId.isBlank()) {
        maxKhasraId = prefix + "0".repeat(paddingLength);
    }

    String numericPart = maxKhasraId.substring(prefix.length());
    long nextNumber;
    try {
        nextNumber = Long.parseLong(numericPart) + 1;
    } catch (NumberFormatException e) {
        throw new RuntimeException("Invalid max khasra ID format: " + maxKhasraId);
    }

    String nextKhasraId = prefix + String.format("%0" + paddingLength + "d", nextNumber);
        System.out.println("Generated new khasraId: " + nextKhasraId);

        String createdByUserId = user.getId().toString();

        JmKhasraDetail entity = new JmKhasraDetail();
        
        entity.setKhasraId(nextKhasraId);
        entity.setKhKhataId(request.getKhataId());
        entity.setKhewatId(request.getKhewatId());
        entity.setVillageId(request.getVillageId());
        entity.setKhasraNo(request.getKhasraNo());
        entity.setKhasraRemark(request.getKhasraRemark());
        
        entity.setAreaKanal(request.getAreaKanal());
        entity.setAreaMarla(request.getAreaMarla());
        entity.setAreaSqftMarabba(request.getAreaSqft());
        entity.setCreateBy(createdByUserId);
        
        
        return jmKhasraDetailRepository.save(entity);
    }


}
