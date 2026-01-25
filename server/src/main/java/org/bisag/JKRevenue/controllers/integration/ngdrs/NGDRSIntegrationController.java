package org.bisag.JKRevenue.controllers.integration.ngdrs;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ngdrs")
@PreAuthorize("hasRole('NGDRS')")
public class NGDRSIntegrationController {

}
