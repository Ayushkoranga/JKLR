package org.bisag.JKRevenue.controllers.integration.jkrevenueplus;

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

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/v1/jkrp")
@PreAuthorize("hasAnyRole('MASTER_ADMIN', 'JKRP')")
public class JKRevenueIntegrationController {

        @Autowired
        private ObjectMapper objectMapper;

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
        public ResponseEntity<ApiResponse<List<DistrictMasters>>> getDistricts() {
                return ResponseEntity.ok(
                                ApiResponse.success(districtMasterService.getDsirticts()));
        }

        // ---------------- TEHSIL ----------------
        @PostMapping("/outbound/tehsil/by-district")
        public ResponseEntity<ApiResponse<List<TehsilMaster>>> getTehsil(
                        @RequestBody DistrictIdRequest request) {

                return ResponseEntity.ok(
                                ApiResponse.success(
                                                tehsilMasterService.getTehsilByDistrict(request.getDistrict())));
        }

        // ---------------- VILLAGE ----------------
        @PostMapping("/outbound/village/by-tehsil")
        public ResponseEntity<ApiResponse<List<VillageMaster>>> getVillage(
                        @RequestBody TehsilIdRequest request) {

                return ResponseEntity.ok(
                                ApiResponse.success(
                                                villageMasterService.getVillageBytehsil(request.getTehsil())));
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
        public ResponseEntity<ApiResponse<Map<String, Object>>> getJamabandi(
                        @RequestBody JamabandiRequest request,
                        HttpServletResponse httpResponse) {

                JsonNode jsonNode = objectMapper.valueToTree(
                                Map.of(
                                                "selectedData", Map.of(
                                                                "khewat", request.getKhewatId(),
                                                                "khata", request.getKhataId(),
                                                                "khasra", request.getKhasraId())));

                Map<String, Object> result = jmKhasraDetailService.getJamabandi(jsonNode, null, httpResponse);

                if (httpResponse.isCommitted()) {
                        return ResponseEntity.noContent().build();
                }

                return ResponseEntity.ok(ApiResponse.success(result));
        }

}
