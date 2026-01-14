package org.bisag.JKRevenue.services;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bisag.JKRevenue.DTO.CreateKhewatRequest;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatDetail;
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


}
