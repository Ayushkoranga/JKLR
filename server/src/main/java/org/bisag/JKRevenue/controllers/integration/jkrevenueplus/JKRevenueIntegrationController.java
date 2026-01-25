package org.bisag.JKRevenue.controllers.integration.jkrevenueplus;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/jkrevenueplus")
@PreAuthorize("hasRole('JKRP')")
public class JKRevenueIntegrationController {

}
