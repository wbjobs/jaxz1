package com.innovativeintelli.configurationmgmt.controller;

import java.util.List;
import java.util.Map;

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

import com.innovativeintelli.configurationmgmt.model.Config;
import com.innovativeintelli.configurationmgmt.model.ConfigHistory;
import com.innovativeintelli.configurationmgmt.service.ConfigService;

@RestController
@RequestMapping("/api")
public class ConfigurationController {

    @Autowired
    private ConfigService configService;

    // ========== 原有端点（保留不动） ==========

    @GetMapping("/uploadconfig")
    public String checkUsernameAvailability(@RequestParam(value = "configid") String configid) {
        return configid + " UPLOADED SUCCESSFULLY";
    }

    // ========== 新增端点 ==========

    /**
     * 查询配置：可选 version 参数，默认返回最新版本。
     */
    @GetMapping("/config/{id}")
    public ResponseEntity<?> getConfig(
            @PathVariable Long id,
            @RequestParam(value = "version", required = false) Integer version) {
        try {
            Object result = configService.getConfig(id, version);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 查询某配置的完整变更历史。
     */
    @GetMapping("/config/{id}/history")
    public ResponseEntity<?> getConfigHistory(@PathVariable Long id) {
        try {
            List<ConfigHistory> history = configService.getHistory(id);
            return ResponseEntity.ok(history);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 新建配置。
     */
    @PostMapping("/config")
    public ResponseEntity<?> createConfig(@RequestBody Config config) {
        try {
            Config saved = configService.createConfig(config);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 更新配置（自动生成历史记录）。
     * 请求体: { "value": "新值", "modifiedBy": "操作人" }
     */
    @PutMapping("/config/{id}")
    public ResponseEntity<?> updateConfig(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        try {
            String newValue = body.get("value");
            String modifiedBy = body.get("modifiedBy");
            Config updated = configService.updateConfig(id, newValue, modifiedBy);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 删除配置。
     */
    @DeleteMapping("/config/{id}")
    public ResponseEntity<?> deleteConfig(@PathVariable Long id) {
        try {
            configService.deleteConfig(id);
            return ResponseEntity.ok("Config deleted successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
