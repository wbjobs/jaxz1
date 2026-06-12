package com.innovativeintelli.configurationmgmt.service;

import com.innovativeintelli.configurationmgmt.model.ConfigHistory;
import com.innovativeintelli.configurationmgmt.repository.ConfigHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Persists config-history rows on behalf of the JPA listener. Runs in a brand-new
 * transaction ({@code REQUIRES_NEW}) so the audit insert never interferes with the
 * in-flight flush of the {@code Config} entity that triggered it.
 */
@Service
public class ConfigHistoryRecorder {

    @Autowired
    private ConfigHistoryRepository configHistoryRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(Long configId, Long version, String oldValue, String newValue, String modifiedBy) {
        ConfigHistory history = new ConfigHistory(configId, version, oldValue, newValue,
                modifiedBy, LocalDateTime.now());
        configHistoryRepository.save(history);
    }
}
