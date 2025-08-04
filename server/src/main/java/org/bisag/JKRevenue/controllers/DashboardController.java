package org.bisag.JKRevenue.controllers;

import org.bisag.JKRevenue.crypto.Crypto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    Crypto crypto;

    @Autowired
    JdbcTemplate template;

}
