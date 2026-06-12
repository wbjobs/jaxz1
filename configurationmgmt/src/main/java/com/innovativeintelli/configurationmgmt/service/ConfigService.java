package com.innovativeintelli.configurationmgmt.service;

import com.innovativeintelli.configurationmgmt.exception.ResourceNotFoundException;
import com.innovativeintelli.configurationmgmt.model.Config;
import com.innovativeintelli.configurationmgmt.model.ConfigHistory;
import com.innovativeintelli.configurationmgmt.payload.ConfigRequest;
import com.innovativeintelli.configurationmgmt.payload.ConfigResponse;
import com.innovativeintelli.configurationmgmt.repository.ConfigHistoryRepository;
import com.innovativeintelli.configurationmgmt.repository.ConfigRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * CRUD for {@link Config} plus version-aware reads. History rows are written automatically
 * by the JPA listener on the entity; this service only owns the {@code version} counter.
 */
@Service
public class ConfigService {

    @Autowired
    private ConfigRepository configRepository;

    @Autowired
    private ConfigHistoryRepository configHistoryRepository;

    @Transactional
    public ConfigResponse create(ConfigRequest request) {
        Config config = new Config(request.getKey(), request.getValue());
        config.setVersion(1L);
        return toResponse(configRepository.save(config));
    }

    @Transactional(readOnly = true)
    public ConfigResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    /**
     * Returns the config as of a specific version. If {@code version} is the current one,
     * the live config is returned; otherwise the matching history snapshot is used. A
     * 404 is raised when the config or the requested version does not exist.
     */
    @Transactional(readOnly = true)
    public ConfigResponse getByVersion(Long id, Long version) {
        Config config = findOrThrow(id);
        if (version.equals(config.getVersion())) {
            return toResponse(config);
        }
        ConfigHistory snapshot = configHistoryRepository.findByConfigIdAndVersion(id, version)
                .orElseThrow(() -> new ResourceNotFoundException("ConfigHistory", "version", version));
        return new ConfigResponse(config.getId(), config.getKey(), snapshot.getNewValue(), snapshot.getVersion());
    }

    @Transactional
    public ConfigResponse update(Long id, ConfigRequest request) {
        Config config = findOrThrow(id);
        config.setValue(request.getValue());
        config.setVersion(config.getVersion() + 1);
        return toResponse(configRepository.save(config));
    }

    @Transactional
    public void delete(Long id) {
        configRepository.delete(findOrThrow(id));
    }

    private Config findOrThrow(Long id) {
        return configRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Config", "id", id));
    }

    private ConfigResponse toResponse(Config config) {
        return new ConfigResponse(config.getId(), config.getKey(), config.getValue(), config.getVersion());
    }
}
