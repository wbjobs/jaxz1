package com.innovativeintelli.configurationmgmt.controller;

import com.innovativeintelli.configurationmgmt.exception.BadRequestException;
import com.innovativeintelli.configurationmgmt.exception.ResourceNotFoundException;
import com.innovativeintelli.configurationmgmt.model.ConfigItem;
import com.innovativeintelli.configurationmgmt.payload.GlobalResponse;
import com.innovativeintelli.configurationmgmt.repository.ConfigItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/config")
public class ConfigurationController {

    @Autowired
    ConfigItemRepository configItemRepository;

    @GetMapping
    public ResponseEntity<GlobalResponse> getAllConfigItems() {
        List<ConfigItem> items = configItemRepository.findAll();
        GlobalResponse response = GlobalResponse.success("Config items retrieved successfully", items);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GlobalResponse> getConfigItemById(@PathVariable(value = "id") Long id) {
        ConfigItem configItem = configItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ConfigItem", "id", id));
        GlobalResponse response = GlobalResponse.success("Config item retrieved successfully", configItem);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/key")
    public ResponseEntity<GlobalResponse> getConfigItemByKey(@RequestParam(value = "configKey") String configKey) {
        ConfigItem configItem = configItemRepository.findByConfigKey(configKey)
                .orElseThrow(() -> new ResourceNotFoundException("ConfigItem", "configKey", configKey));
        GlobalResponse response = GlobalResponse.success("Config item retrieved successfully", configItem);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/category")
    public ResponseEntity<GlobalResponse> getConfigItemsByCategory(@RequestParam(value = "category") String category) {
        List<ConfigItem> items = configItemRepository.findByCategory(category);
        GlobalResponse response = GlobalResponse.success("Config items by category retrieved successfully", items);
        return ResponseEntity.ok(response);
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @PostMapping
    public ResponseEntity<GlobalResponse> createConfigItem(@Valid @RequestBody ConfigItem configItem) {
        if (configItemRepository.existsByConfigKey(configItem.getConfigKey())) {
            throw new BadRequestException("Config item with key '" + configItem.getConfigKey() + "' already exists");
        }
        ConfigItem savedItem = configItemRepository.save(configItem);
        GlobalResponse response = GlobalResponse.success("Config item created successfully", savedItem);
        return ResponseEntity.ok(response);
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @PutMapping("/{id}")
    public ResponseEntity<GlobalResponse> updateConfigItem(
            @PathVariable(value = "id") Long id,
            @Valid @RequestBody ConfigItem configItemDetails) {
        ConfigItem configItem = configItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ConfigItem", "id", id));

        if (!configItem.getConfigKey().equals(configItemDetails.getConfigKey())
                && configItemRepository.existsByConfigKey(configItemDetails.getConfigKey())) {
            throw new BadRequestException("Config item with key '" + configItemDetails.getConfigKey() + "' already exists");
        }

        configItem.setConfigKey(configItemDetails.getConfigKey());
        configItem.setConfigValue(configItemDetails.getConfigValue());
        configItem.setDescription(configItemDetails.getDescription());
        configItem.setCategory(configItemDetails.getCategory());

        ConfigItem updatedItem = configItemRepository.save(configItem);
        GlobalResponse response = GlobalResponse.success("Config item updated successfully", updatedItem);
        return ResponseEntity.ok(response);
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @DeleteMapping("/{id}")
    public ResponseEntity<GlobalResponse> deleteConfigItem(@PathVariable(value = "id") Long id) {
        ConfigItem configItem = configItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ConfigItem", "id", id));
        configItemRepository.delete(configItem);
        GlobalResponse response = GlobalResponse.success("Config item deleted successfully", null);
        return ResponseEntity.ok(response);
    }
}
