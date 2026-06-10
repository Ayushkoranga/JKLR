package org.bisag.JKRevenue.controllers.integration.ngdrs;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.AllArgsConstructor;

/**
 * Controller for managing the integration of NGDRS (National Generic Document
 * Registration System) data.
 * 
 * This controller contains endpoints for handling requests related to NGDRS
 * integration,
 * and is secured using @PreAuthorize to ensure that only authorized roles can
 * access the resources.
 * 
 * Author: Rajat Gaur, Software Developer
 */
@RestController
@RequestMapping("/api/v1/ngdrs")
@PreAuthorize("hasAnyRole('MASTER_ADMIN', 'NGDRS')")
@AllArgsConstructor
public class NGDRSIntegrationController {

}
