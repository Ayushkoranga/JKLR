package org.bisag.JKRevenue.services;

import java.util.List;

import org.bisag.JKRevenue.DTO.VillageOption;
import org.bisag.JKRevenue.models.TehsilMaster;
import org.bisag.JKRevenue.models.VillageMaster;
import org.bisag.JKRevenue.repository.VillageMasterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class VillageMasterService {

    @Autowired
    VillageMasterRepository villageMasterRepository;

    public List<VillageMaster> getVillageBytehsil(long tehsil) {
        try {
            List<VillageMaster> village = villageMasterRepository.findByTehIdOrderByVillNameEAsc(tehsil);
            return village;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting Tehsil");
        }
    }

    public List<VillageOption> getVillageByTehsilMultiSelect(
            long districtId,
            long tehsilId,
            boolean isEdit,
            Long userId) {
        try {
            return villageMasterRepository.findVillagesForNaibTehsildar(
                    districtId,
                    tehsilId,
                    isEdit,
                    isEdit ? userId : null);
        } catch (Exception ex) {
            throw new RuntimeException("Error getting villages", ex);
        }
    }

    public List<VillageOption> getAssignedVillages(
            long districtId,
            long tehsilId,
            Long userId) {
        try {
            return villageMasterRepository.findAssignedVillagesForNaibTehsildarOrGirdawar(
                    districtId,
                    tehsilId,
                    userId);
        } catch (Exception ex) {
            throw new RuntimeException("Error getting villages", ex);
        }
    }

}
