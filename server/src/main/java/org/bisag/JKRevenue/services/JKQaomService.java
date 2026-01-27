package org.bisag.JKRevenue.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
    
    public JKQaom createQaom(String nameE, String nameU, String nameH) {
        String last = jkQaomRepository.findLastQaomId();
        int nextId = (last == null) ? 1 : Integer.parseInt(last) + 1;

        JKQaom qaom = new JKQaom();
        qaom.setQaomId(String.valueOf(nextId));
        qaom.setQaomNameE(nameE);
        qaom.setQaomNameU(nameU);
        qaom.setQaomNameH(nameH);
        qaom.setMutOnline((short) 0);
        qaom.setQaomSeq((short) 1);
        qaom.setShowInReport((short) 0);

        return jkQaomRepository.save(qaom);
    }

    public List<JKQaom> createBulkQaom(List<Map<String, String>> reqList) {

        // Get last existing ID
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
            q.setQaomNameE(en);
            q.setQaomNameU(ur);
            q.setQaomNameH(hi);

            // Defaults
            q.setMutOnline((short) 0);
            q.setShowInReport((short) 0);
            q.setQaomSeq((short) 1);

            result.add(q);
        }

        return jkQaomRepository.saveAll(result);
    }


}
