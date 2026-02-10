package org.bisag.JKRevenue.controllers.integration.jkrevenueplus;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.bisag.JKRevenue.models.DistrictMasters;
import org.bisag.JKRevenue.models.TehsilMaster;
import org.bisag.JKRevenue.models.VillageMaster;
import org.bisag.JKRevenue.payload.request.DistrictIdRequest;
import org.bisag.JKRevenue.payload.request.JamabandiRequest;
import org.bisag.JKRevenue.payload.request.KhasraRequest;
import org.bisag.JKRevenue.payload.request.KhewatRequest;
import org.bisag.JKRevenue.payload.request.TehsilIdRequest;
import org.bisag.JKRevenue.payload.request.VillageIdRequest;
import org.bisag.JKRevenue.payload.response.ApiResponse;
import org.bisag.JKRevenue.services.DistrictMasterService;
import org.bisag.JKRevenue.services.JmKhasraDetailService;
import org.bisag.JKRevenue.services.JmKhewatDetailService;
import org.bisag.JKRevenue.services.JmKhewatKhataService;
import org.bisag.JKRevenue.services.TehsilMasterService;
import org.bisag.JKRevenue.services.VillageMasterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/v1/jkrp")
@PreAuthorize("hasAnyRole('MASTER_ADMIN', 'JKRP')")
public class JKRevenueIntegrationController {

        @Autowired
        private DistrictMasterService districtMasterService;

        @Autowired
        private TehsilMasterService tehsilMasterService;

        @Autowired
        private VillageMasterService villageMasterService;

        @Autowired
        private JmKhewatDetailService jmKhewatDetailService;

        @Autowired
        private JmKhewatKhataService jmKhewatKhataService;

        @Autowired
        private JmKhasraDetailService jmKhasraDetailService;

        // ---------------- DISTRICTS ----------------
        @PostMapping("/outbound/districts")
        public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getDistricts() {
                List<Map<String, Object>> response = districtMasterService.getDsirticts()
                                .stream()
                                .map(d -> {
                                        Map<String, Object> map = new LinkedHashMap<>();
                                        map.put("districtId", d.getDistId());
                                        map.put("districtName", d.getDistNameE());
                                        return map;
                                })
                                .toList();
                return ResponseEntity.ok(
                                ApiResponse.success(response));
        }

        // ---------------- TEHSIL ----------------
        @PostMapping("/outbound/tehsil/by-district")
        public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getTehsil(
                        @RequestBody DistrictIdRequest request) {
                List<Map<String, Object>> response = tehsilMasterService.getTehsilByDistrict(request.getDistrict())
                                .stream()
                                .map(t -> {
                                        Map<String, Object> map = new LinkedHashMap<>();
                                        map.put("tehsilId", t.getTehId());
                                        map.put("tehsilName", t.getTehNameE());
                                        return map;
                                })
                                .toList();
                return ResponseEntity.ok(
                                ApiResponse.success(response));
        }

        // ---------------- VILLAGE ----------------
        @PostMapping("/outbound/village/by-tehsil")
        public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getVillage(
                        @RequestBody TehsilIdRequest request) {
                List<Map<String, Object>> response = villageMasterService.getVillageBytehsil(request.getTehsil())
                                .stream()
                                .map(v -> {
                                        Map<String, Object> map = new LinkedHashMap<>();
                                        map.put("villageId", v.getVillId());
                                        map.put("villageName", v.getVillNameE());
                                        return map;
                                })
                                .toList();
                return ResponseEntity.ok(
                                ApiResponse.success(response));
        }

        // ---------------- KHEWAT ----------------
        @PostMapping("/outbound/khewat/by-village")
        public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getKhewat(
                        @RequestBody VillageIdRequest request) {

                return ResponseEntity.ok(
                                ApiResponse.success(
                                                jmKhewatDetailService.getKhewatByVillage(request.getVillageId())));
        }

        // ---------------- KHATA ----------------
        @PostMapping("/outbound/khata/by-village-and-khewat")
        public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getKhata(
                        @RequestBody KhewatRequest request) {

                return ResponseEntity.ok(
                                ApiResponse.success(
                                                jmKhewatKhataService.getKhataByKhewatByVillage(
                                                                request.getVillageId(),
                                                                request.getKhewatId())));
        }

        // ---------------- KHASRA ----------------
        @PostMapping("/outbound/khata/by-village-and-khata")
        public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getKhasra(
                        @RequestBody KhasraRequest request) {

                return ResponseEntity.ok(
                                ApiResponse.success(
                                                jmKhasraDetailService.getKhasraByKhataByVillage(
                                                                request.getVillageId(),
                                                                request.getKhataId())));
        }

        // ---------------- JAMABANDI ----------------
        @PostMapping("/outbound/jamabandi/by-khewat-and-khata-and-khasra")
        public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getJamabandi(
                        @RequestBody JamabandiRequest request,
                        HttpServletResponse httpResponse) {

                return ResponseEntity.ok(
                                ApiResponse.success(jmKhasraDetailService
                                                .getJamabandiForIntegration(request.getKhasraId())));
        }

}
