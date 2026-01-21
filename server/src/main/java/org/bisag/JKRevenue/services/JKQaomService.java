package org.bisag.JKRevenue.services;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.repository.JKQaomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class JKQaomService {

    @Autowired
    private JKQaomRepository jkQaomRepository;

    public List<Map<String, Object>> getAllQaoms() {
        try {
            return jkQaomRepository.findAllCaste();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error getting data");
        }
    }
}
