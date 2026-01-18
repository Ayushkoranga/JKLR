package org.bisag.JKRevenue.services;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.DTO.CreateKhasraRequest;
import org.bisag.JKRevenue.DTO.CreateKhataRequest;
import org.bisag.JKRevenue.DTO.CreateKhewatRequest;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.jamabandi.JmKhasraDetail;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatDetail;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatKhata;
import org.bisag.JKRevenue.payload.request.DeleteKhasraRequest;
import org.bisag.JKRevenue.repository.JmKhasraDetailRepository;
import org.bisag.JKRevenue.repository.JmKhewatDetailRepository;
import org.bisag.JKRevenue.repository.JmKhewatKhataRepository;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class KhewatAmendmentService {
    

    JmKhewatDetailRepository jmKhewatDetailRepository;
    JmKhewatKhataRepository jmKhewatKhataRepository;
    JmKhasraDetailRepository jmKhasraDetailRepository;

    public JmKhewatDetail createKhewat(CreateKhewatRequest request, User user) {
        String khewatNo = request.getKhewatNo() != null ? request.getKhewatNo().trim() : "";
        
        boolean exists = jmKhewatDetailRepository.existsByVillageIdAndKhewatNo(
            request.getVillageId(),
            khewatNo
        );

        if (exists) {
            throw new RuntimeException("Khewat No " + request.getKhewatNo() + " already exists in this village.");
        }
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
        entity.setOldKhewatNo(request.getOldKhewatNo());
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

        String khataNo = request.getKhataNo() != null ? request.getKhataNo().trim() : "";
        boolean isKhataExist = jmKhewatKhataRepository.checkKhataInKhewat(
                request.getVillageId(),
                request.getKhewatId(),
                khataNo
        );

        if (isKhataExist) {
            throw new RuntimeException("Khata no. already Exist in this Khewat for this village");
        }

        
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
        entity.setOldKhataNo(request.getOldKhataNo());
        entity.setCreateBy(createdByUserId);
        entity.setCreateDate(Timestamp.valueOf(LocalDateTime.now()));

        return jmKhewatKhataRepository.save(entity);
    }


    public JmKhasraDetail createKhasra(CreateKhasraRequest request, User user) {

        String khasraNo = request.getKhasraNo() != null ? request.getKhasraNo().trim() : "";
        boolean isKhasraExist = jmKhasraDetailRepository.checkKhasraInKhata(
                request.getVillageId(),
                request.getKhewatId(),
                request.getKhataId(), 
                khasraNo
        );

        if (isKhasraExist) {
            throw new RuntimeException("Khasra no. already Exist in this khata for this Khewat");
        }
        String maxKhasraId = jmKhasraDetailRepository.findMaxKhasraId();
        System.out.println("Current max khasraId: " + maxKhasraId);

        String prefix = "DI";            
        int paddingLength = 13;    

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

    @Transactional
    public void deleteKhewat(BigDecimal villageId, String khewatId, User user) {    

        // 1) delete khasra first
        jmKhasraDetailRepository.deleteByVillageIdAndKhewatId(villageId, khewatId);

        // 2) delete khata second
        jmKhewatKhataRepository.deleteByVillageIdAndKhewatId(villageId, khewatId);

        // 3) delete khewat last
        jmKhewatDetailRepository.deleteByVillageIdAndKhewatId(villageId, khewatId);
    }

    @Transactional
    public void deleteKhata(BigDecimal villageId, String khewatId, String khataId, User user) {

        // 1) delete khasra first (child)
        jmKhasraDetailRepository.deleteByVillageIdAndKhewatIdAndKhataId(villageId, khewatId, khataId);

        // 2) delete khata (parent)
        jmKhewatKhataRepository.deleteByVillageIdAndKhewatIdAndKhataId(villageId, khewatId, khataId);
    }


    @Transactional
    public void deleteKhasra(DeleteKhasraRequest request, User user) {

        if (request.getVillageId() == null) {
            throw new RuntimeException("Village ID is required");
        }

        if (request.getKhewatId() == null || request.getKhewatId().trim().isEmpty()) {
            throw new RuntimeException("Khewat ID is required");
        }

        if (request.getKhataId() == null || request.getKhataId().trim().isEmpty()) {
            throw new RuntimeException("Khata ID is required");
        }

        if (request.getKhasraId() == null || request.getKhasraId().trim().isEmpty()) {
            throw new RuntimeException("Khasra ID is required");
        }

        boolean exists = jmKhasraDetailRepository.existsKhasraForDelete(
                request.getVillageId(),
                request.getKhewatId().trim(),
                request.getKhataId().trim(),
                request.getKhasraId().trim()
        );

        if (!exists) {
            throw new RuntimeException("Khasra not found for selected Village/Khewat/Khata");
        }

        int deleted = jmKhasraDetailRepository.deleteKhasraSecure(
                request.getVillageId(),
                request.getKhewatId().trim(),
                request.getKhataId().trim(),
                request.getKhasraId().trim()
        );

        if (deleted <= 0) {
            throw new RuntimeException("Failed to delete Khasra");
        }
    }




}
