package org.bisag.JKRevenue.controllers.integration.jkrevenueplus;

import java.util.List;
import java.util.Map;
import org.bisag.JKRevenue.DTO.IdValueDTO;
import org.bisag.JKRevenue.payload.request.DistrictIdRequest;
import org.bisag.JKRevenue.payload.request.InboundJamabandiRequest;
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
import jakarta.validation.Valid;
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

        @PostMapping("/outbound/districts")
        public ResponseEntity<ApiResponse<List<IdValueDTO>>> getDistricts() {
                // Retrieve the list of districts
                List<IdValueDTO> response = districtMasterService.getDsirticts()
                                .stream()
                                .map(d -> new IdValueDTO(d.getDistId(), d.getDistNameE()))
                                .toList();
                return ResponseEntity.ok(ApiResponse.success(response));
        }

        @PostMapping("/outbound/tehsil/by-district")
        public ResponseEntity<ApiResponse<List<IdValueDTO>>> getTehsil(
                        @RequestBody DistrictIdRequest request) {
                List<IdValueDTO> response = tehsilMasterService.getTehsilByDistrict(request.getDistrict())
                                .stream()
                                .map(t -> new IdValueDTO(t.getTehId(), t.getTehNameE()))
                                .toList();
                return ResponseEntity.ok(ApiResponse.success(response));
        }

        @PostMapping("/outbound/village/by-tehsil")
        public ResponseEntity<ApiResponse<List<IdValueDTO>>> getVillage(
                        @RequestBody TehsilIdRequest request) {
                List<IdValueDTO> response = villageMasterService.getVillageBytehsil(request.getTehsil())
                                .stream()
                                .map(v -> new IdValueDTO(v.getVillId(), v.getVillNameE()))
                                .toList();
                return ResponseEntity.ok(ApiResponse.success(response));
        }

        @PostMapping("/outbound/khewat/by-village")
        public ResponseEntity<ApiResponse<List<IdValueDTO>>> getKhewat(
                        @RequestBody VillageIdRequest request) {
                List<IdValueDTO> response = jmKhewatDetailService.getKhewatByVillage(request.getVillageId())
                                .stream()
                                .map(khewat -> new IdValueDTO(khewat.get("khewatID"), khewat.get("khewatNo")))
                                .toList();
                return ResponseEntity.ok(ApiResponse.success(response));
        }

        @PostMapping("/outbound/khata/by-village-and-khewat")
        public ResponseEntity<ApiResponse<List<IdValueDTO>>> getKhata(
                        @RequestBody KhewatRequest request) {
                List<IdValueDTO> response = jmKhewatKhataService.getKhataByKhewatByVillage(
                                request.getVillageId(), request.getKhewatId())
                                .stream()
                                .map(khata -> new IdValueDTO(khata.get("khataid"), khata.get("khatano")))
                                .toList();
                return ResponseEntity.ok(ApiResponse.success(response));
        }

        @PostMapping("/outbound/khasra/by-village-and-khata")
        public ResponseEntity<ApiResponse<List<IdValueDTO>>> getKhasra(
                        @RequestBody KhasraRequest request) {
                List<IdValueDTO> response = jmKhasraDetailService.getKhasraByKhataByVillage(
                                request.getVillageId(), request.getKhataId())
                                .stream()
                                .map(khasra -> new IdValueDTO(khasra.get("khasraid"), khasra.get("khasrano")))
                                .toList();
                return ResponseEntity.ok(ApiResponse.success(response));
        }

        @PostMapping("/outbound/jamabandi/by-hierarchy")
        public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getJamabandi(
                        @RequestBody JamabandiRequest request,
                        HttpServletResponse httpResponse) {
                return ResponseEntity.ok(
                                ApiResponse.success(jmKhasraDetailService
                                                .getJamabandiForIntegration(request.getKhasraId())));
        }

        @PostMapping("/outbound/jamabandi/by-location")
        public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getJamabandiByDistrictTehsilVillageKhasrano(
                        @RequestBody JamabandiRequest request,
                        HttpServletResponse httpResponse) {
                return ResponseEntity.ok(
                                ApiResponse.success(jmKhasraDetailService
                                                .getJamabandiForIntegration(
                                                                request.getDistrictId(),
                                                                request.getTehsilId(),
                                                                request.getVillageId(),
                                                                request.getKhasraNo())));
        }

        @PostMapping("/inbound/mutation")
        public ResponseEntity<ApiResponse<Object>> inboundJamabandi(
                        @Valid @RequestBody InboundJamabandiRequest request,
                        HttpServletResponse httpResponse) {

                try {

                        // service call
                        // Object response = service.saveInboundJamabandi(request);

                        System.out.println(request);

                        return ResponseEntity.ok(
                                        ApiResponse.success("Mutation received successfully"));

                } catch (Exception e) {

                        return ResponseEntity.internalServerError()
                                        .body(ApiResponse.error(e.getMessage()));
                }
        }
}
