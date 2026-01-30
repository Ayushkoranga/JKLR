package org.bisag.JKRevenue.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.bisag.JKRevenue.models.jamabandi.JKQaom;
import org.bisag.JKRevenue.repository.JKQaomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

@Service
@Transactional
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

    @Transactional
    public List<JKQaom> createBulkQaom(List<Map<String, String>> reqList) {

        // Fetch existing lowercased Qaom english names
        List<String> existingLowerList = jkQaomRepository.findAllEnglishLower();
        Set<String> existingLower = existingLowerList.stream()
                .filter(Objects::nonNull)
                .map(s -> s.trim().toLowerCase())
                .collect(Collectors.toSet());

        // Check duplicates
        List<String> dup = new ArrayList<>();
        for (Map<String, String> r : reqList) {
            String en = r.get("qaomNameE");
            if (en == null) continue;
            String norm = en.trim().toLowerCase();
            if (existingLower.contains(norm)) {
                dup.add(en.trim());
            }
        }

        if (!dup.isEmpty()) {
            throw new RuntimeException("Duplicate Qaoms already exist: " + String.join(", ", dup));
        }

        String lastIdStr = jkQaomRepository.findMaxQaomId();
        int lastId = lastIdStr == null ? 0 : Integer.parseInt(lastIdStr);

        List<JKQaom> result = new ArrayList<>();

        for (Map<String, String> r : reqList) {
            String en = r.get("qaomNameE");
            String ur = r.get("qaomNameU");
            String hi = r.get("qaomNameH");

            lastId++;

            JKQaom q = new JKQaom();
            q.setQaomId(String.valueOf(lastId));
            q.setQaomNameE(en != null ? en.trim() : null);
            q.setQaomNameU(ur != null ? ur.trim() : null);
            q.setQaomNameH(hi != null ? hi.trim() : null);

            q.setMutOnline((short) 0);
            q.setShowInReport((short) 0);
            q.setQaomSeq((short) 1);

            result.add(q);
        }

        return jkQaomRepository.saveAll(result);
    }


    public Map<String, Object> getPagedQaoms(int page, int size, String search) {
        int offset = page * size;
        search = (search == null || search.isBlank()) ? null : search.trim();

        List<JKQaom> data = jkQaomRepository.findAllPaged(search, size, offset);
        int total = jkQaomRepository.countAll(search);

        Map<String, Object> res = new HashMap<>();
        res.put("content", data);
        res.put("total", total);
        res.put("page", page);
        res.put("size", size);

        return res;
    }



}
