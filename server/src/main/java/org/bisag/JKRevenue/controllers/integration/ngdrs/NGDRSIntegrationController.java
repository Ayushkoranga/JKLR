package org.bisag.JKRevenue.controllers.integration.ngdrs;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ngdrs")
@PreAuthorize("hasAnyRole('MASTER_ADMIN', 'NGDRS')")
public class NGDRSIntegrationController {

}
