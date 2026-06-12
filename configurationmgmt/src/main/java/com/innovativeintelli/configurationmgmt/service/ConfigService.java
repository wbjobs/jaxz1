package com.innovativeintelli.configurationmgmt.service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.innovativeintelli.configurationmgmt.model.Config;
import com.innovativeintelli.configurationmgmt.model.ConfigHistory;
import com.innovativeintelli.configurationmgmt.repository.ConfigHistoryJpaRepository;
import com.innovativeintelli.configurationmgmt.repository.ConfigJpaRepository;

@Service
public class ConfigService {

    @Autowired
    private ConfigJpaRepository configJpaRepository;

    @Autowired
    private ConfigHistoryJpaRepository configHistoryJpaRepository;

    /**
     * 查询配置：version 为空返回最新，否则查指定版本的历史快照。
     */
    @Transactional(readOnly = true)
    public Object getConfig(Long id, Integer version) {
        Config config = configJpaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Config not found with id: " + id));

        if (version == null || version.equals(config.getVersion())) {
            return config;
        }

        return configHistoryJpaRepository.findByConfigIdAndVersion(id, version)
                .orElseThrow(() -> new RuntimeException(
                        "History not found for config id: " + id + ", version: " + version));
    }

    /**
     * 获取某配置的全部变更历史。
     */
    @Transactional(readOnly = true)
    public List<ConfigHistory> getHistory(Long configId) {
        if (!configJpaRepository.existsById(configId)) {
            throw new RuntimeException("Config not found with id: " + configId);
        }
        return configHistoryJpaRepository.findByConfigIdOrderByVersionDesc(configId);
    }

    /**
     * 新建配置（不生成历史记录）。
     */
    @Transactional
    public Config createConfig(Config config) {
        return configJpaRepository.save(config);
    }

    /**
     * 更新配置并自动生成一条历史记录。
     */
    @Transactional
    public Config updateConfig(Long id, String newValue, String modifiedBy) {
        Config config = configJpaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Config not found with id: " + id));

        String oldValue = config.getValue();
        Integer currentVersion = config.getVersion();

        // 更新配置值（@Version 会自动递增 version）
        config.setValue(newValue);
        Config saved = configJpaRepository.save(config);

        // 自动生成一条历史记录
        ConfigHistory history = new ConfigHistory(
                saved.getId(),
                saved.getVersion(),
                oldValue,
                newValue,
                modifiedBy != null ? modifiedBy : "system"
        );
        configHistoryJpaRepository.save(history);

        return saved;
    }

    /**
     * 删除配置。
     */
    @Transactional
    public void deleteConfig(Long id) {
        if (!configJpaRepository.existsById(id)) {
            throw new RuntimeException("Config not found with id: " + id);
        }
        configJpaRepository.deleteById(id);
    }
}
