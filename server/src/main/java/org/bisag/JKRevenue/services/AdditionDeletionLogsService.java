package org.bisag.JKRevenue.services;

import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.logs.AdditionDeletionLogs;
import org.bisag.JKRevenue.repository.AdditionDeletionLogsRepository;
import org.springframework.stereotype.Service;

@Service
public class AdditionDeletionLogsService {

    private final AdditionDeletionLogsRepository logsRepository;

    public AdditionDeletionLogsService(AdditionDeletionLogsRepository logsRepository) {
        this.logsRepository = logsRepository;
    }

    public void saveLog(
            User user,
            String actionType,
            String module,
            String description,
            Long villageId,
            String khewatId,
            String khataId,
            String khasraId) {
        AdditionDeletionLogs log = new AdditionDeletionLogs();

        log.setUserId(user.getId());
        log.setUsername(user.getUsername());
        log.setEmail(user.getEmail());
        log.setName(user.getName());
        log.setMobile(user.getMobile());
        log.setActionType(actionType);
        log.setModule(module);
        log.setDescription(description);
        log.setVillageId(villageId);
        log.setKhewatId(khewatId);
        log.setKhataId(khataId);
        log.setKhasraId(khasraId);

        logsRepository.save(log);
    }
}
