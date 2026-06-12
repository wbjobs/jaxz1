package com.innovativeintelli.configurationmgmt.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.innovativeintelli.configurationmgmt.exception.BadRequestException;
import com.innovativeintelli.configurationmgmt.model.ConfigItem;
import com.innovativeintelli.configurationmgmt.payload.GlobalResponse;
import com.innovativeintelli.configurationmgmt.repository.ConfigItemRepository;


@RestController
@RequestMapping("/api/config")
public class ConfigurationController {

    @Autowired
    private ConfigItemRepository configItemRepository;

    private static final Logger logger = LoggerFactory.getLogger(ConfigurationController.class);

    @GetMapping("/uploadconfig")
    public String uploadConfig(@RequestParam(value = "configid") String configid) {
        return configid + " UPLOADED SUCCESSFULLY";
    }

    @PostMapping
    public GlobalResponse createConfig(@RequestBody ConfigItem configItem) {
        validateConfigItem(configItem);
        if (configItemRepository.existsByConfigKey(configItem.getConfigKey())) {
            throw new BadRequestException("Config key '" + configItem.getConfigKey() + "' already exists");
        }
        configItem.setId(null);
        ConfigItem saved = configItemRepository.save(configItem);
        logger.info("Created config item with id {}", saved.getId());
        return buildResponse("Config item created successfully", saved);
    }

    @GetMapping
    public GlobalResponse getAllConfigs() {
        List<ConfigItem> items = configItemRepository.findAll();
        return buildResponse("Config items fetched successfully", items);
    }

    @GetMapping("/{id}")
    public GlobalResponse getConfig(@PathVariable("id") Long id) {
        ConfigItem item = configItemRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Config item not found with id " + id));
        return buildResponse("Config item fetched successfully", item);
    }

    @PutMapping("/{id}")
    public GlobalResponse updateConfig(@PathVariable("id") Long id, @RequestBody ConfigItem configItem) {
        validateConfigItem(configItem);
        ConfigItem existing = configItemRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Config item not found with id " + id));
        configItemRepository.findByConfigKey(configItem.getConfigKey())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new BadRequestException("Config key '" + configItem.getConfigKey() + "' already exists");
                });
        existing.setConfigKey(configItem.getConfigKey());
        existing.setConfigValue(configItem.getConfigValue());
        existing.setDescription(configItem.getDescription());
        ConfigItem saved = configItemRepository.save(existing);
        logger.info("Updated config item with id {}", saved.getId());
        return buildResponse("Config item updated successfully", saved);
    }

    @DeleteMapping("/{id}")
    public GlobalResponse deleteConfig(@PathVariable("id") Long id) {
        ConfigItem existing = configItemRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Config item not found with id " + id));
        configItemRepository.delete(existing);
        logger.info("Deleted config item with id {}", id);
        return buildResponse("Config item deleted successfully", null);
    }

    private void validateConfigItem(ConfigItem configItem) {
        if (configItem == null) {
            throw new BadRequestException("Request body is required");
        }
        if (configItem.getConfigKey() == null || configItem.getConfigKey().trim().isEmpty()) {
            throw new BadRequestException("Config key must not be blank");
        }
        if (configItem.getConfigValue() == null || configItem.getConfigValue().trim().isEmpty()) {
            throw new BadRequestException("Config value must not be blank");
        }
    }

    private GlobalResponse buildResponse(String message, Object data) {
        GlobalResponse response = new GlobalResponse();
        response.setMessage(message);
        response.setData(data);
        return response;
    }
}
