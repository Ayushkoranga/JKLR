package org.bisag.JKRevenue.controllers.integration.jkrevenueplus;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;

/**
 * Controller for managing the integration of JK Revenue data,
 * handling various requests related to districts, tehsils, villages,
 * khewats, khatas, khasras, and jamabandis.
 * 
 * Each endpoint is secured using @PreAuthorize to ensure that only authorized
 * roles can access the resources. The responses are wrapped in a custom
 * ApiResponse format.
 * 
 * Author: Rajat Gaur, Software Developer
 */
@RestController
@RequestMapping("/api/v1/jkrp")
@PreAuthorize("hasAnyRole('MASTER_ADMIN', 'JKRP')")
@AllArgsConstructor
public class JKRevenueIntegrationController {

        private final DistrictMasterService districtMasterService;
        private final TehsilMasterService tehsilMasterService;
        private final VillageMasterService villageMasterService;
        private final JmKhewatDetailService jmKhewatDetailService;
        private final JmKhewatKhataService jmKhewatKhataService;
        private final JmKhasraDetailService jmKhasraDetailService;

        /**
         * Fetches the list of districts from the DistrictMasterService and returns
         * them in a standardized response format.
         * 
         * @return ResponseEntity containing a list of districts wrapped in ApiResponse
         */
        @PostMapping("/outbound/districts")
        public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getDistricts() {
                // Retrieve the list of districts
                List<Map<String, Object>> response = districtMasterService.getDsirticts()
                                .stream()
                                .map(d -> {
                                        Map<String, Object> map = new LinkedHashMap<>();
                                        map.put("districtId", d.getDistId());
                                        map.put("districtName", d.getDistNameE());
                                        return map;
                                })
                                .toList();
                return ResponseEntity.ok(ApiResponse.success(response));
        }

        /**
         * Fetches the list of tehsils for a given district based on the provided
         * districtIdRequest.
         * 
         * @param request The request containing the district ID.
         * @return ResponseEntity containing a list of tehsils wrapped in ApiResponse
         */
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
                return ResponseEntity.ok(ApiResponse.success(response));
        }

        /**
         * Fetches the list of villages for a given tehsil based on the provided
         * tehsilIdRequest.
         * 
         * @param request The request containing the tehsil ID.
         * @return ResponseEntity containing a list of villages wrapped in ApiResponse
         */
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
                return ResponseEntity.ok(ApiResponse.success(response));
        }

        /**
         * Fetches the list of khewats for a given village based on the provided
         * villageIdRequest.
         * Only 'khewatId' and 'khewatNo' fields are returned in the response.
         * 
         * @param request The request containing the village ID.
         * @return ResponseEntity containing a list of khewats wrapped in ApiResponse
         */
        @PostMapping("/outbound/khewat/by-village")
        public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getKhewat(
                        @RequestBody VillageIdRequest request) {
                List<Map<String, Object>> response = jmKhewatDetailService.getKhewatByVillage(request.getVillageId())
                                .stream()
                                .map(khewat -> {
                                        Map<String, Object> map = new LinkedHashMap<>();
                                        map.put("khewatId", khewat.get("khewatID"));
                                        map.put("khewatNo", khewat.get("khewatNo"));
                                        return map;
                                })
                                .collect(Collectors.toList());
                return ResponseEntity.ok(ApiResponse.success(response));
        }

        /**
         * Fetches the list of khatas for a given village and khewat based on the
         * provided khewatRequest.
         * 
         * @param request The request containing both village ID and khewat ID.
         * @return ResponseEntity containing a list of khatas wrapped in ApiResponse
         */
        @PostMapping("/outbound/khata/by-village-and-khewat")
        public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getKhata(
                        @RequestBody KhewatRequest request) {
                List<Map<String, Object>> response = jmKhewatKhataService.getKhataByKhewatByVillage(
                                request.getVillageId(), request.getKhewatId())
                                .stream()
                                .map(khata -> {
                                        Map<String, Object> map = new LinkedHashMap<>();
                                        map.put("khataId", khata.get("khataid"));
                                        map.put("khataNo", khata.get("khatano"));
                                        return map;
                                })
                                .collect(Collectors.toList());
                return ResponseEntity.ok(ApiResponse.success(response));
        }

        /**
         * Fetches the list of khasras for a given village and khata based on the
         * provided khasraRequest.
         * 
         * @param request The request containing both village ID and khata ID.
         * @return ResponseEntity containing a list of khasras wrapped in ApiResponse
         */
        @PostMapping("/outbound/khasra/by-village-and-khata")
        public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getKhasra(
                        @RequestBody KhasraRequest request) {
                List<Map<String, Object>> response = jmKhasraDetailService.getKhasraByKhataByVillage(
                                request.getVillageId(), request.getKhataId())
                                .stream()
                                .map(khasra -> {
                                        Map<String, Object> map = new LinkedHashMap<>();
                                        map.put("khasraId", khasra.get("khasraid"));
                                        map.put("khasraNo", khasra.get("khasrano"));
                                        return map;
                                })
                                .collect(Collectors.toList());
                return ResponseEntity.ok(ApiResponse.success(response));
        }

        /**
         * Fetches the Jamabandi data for a given khasra ID.
         * 
         * @param request      The request containing the khasra ID.
         * @param httpResponse The HTTP response to be used for setting response
         *                     headers.
         * @return ResponseEntity containing the Jamabandi data wrapped in ApiResponse
         */
        @PostMapping("/outbound/jamabandi/by-khewat-and-khata-and-khasra")
        public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getJamabandi(
                        @RequestBody JamabandiRequest request,
                        HttpServletResponse httpResponse) {
                return ResponseEntity.ok(
                                ApiResponse.success(jmKhasraDetailService
                                                .getJamabandiForIntegration(request.getKhasraId())));
        }

        /**
         * Fetches the Jamabandi data for a given districtID, tehsildID,
         * villageID, khasraNo, khasraID.
         * 
         * @param request      The request containing the districtID, tehsildID,
         *                     villageID, khasraNo, khasraID.
         * @param httpResponse The HTTP response to be used for setting response
         *                     headers.
         * @return ResponseEntity containing the Jamabandi data wrapped in ApiResponse
         */
        @PostMapping("/outbound/jamabandi/by-district-tehsil-village-khasra")
        public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getJamabandiByDistrictTehsilVillageKhasra(
                        @RequestBody JamabandiRequest request,
                        HttpServletResponse httpResponse) {
                return ResponseEntity.ok(
                                ApiResponse.success(jmKhasraDetailService
                                                .getJamabandiForIntegration(
                                                                request.getDistrictId(),
                                                                request.getTehsilId(),
                                                                request.getVillageId(),
                                                                request.getKhasraNo(),
                                                                request.getKhasraId())));
        }
}
