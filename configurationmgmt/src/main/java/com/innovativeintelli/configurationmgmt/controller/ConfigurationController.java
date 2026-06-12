package com.innovativeintelli.configurationmgmt.controller;

import com.innovativeintelli.configurationmgmt.payload.ApiResponse;
import com.innovativeintelli.configurationmgmt.payload.ConfigRequest;
import com.innovativeintelli.configurationmgmt.payload.ConfigResponse;
import com.innovativeintelli.configurationmgmt.service.ConfigService;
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


@RestController
@RequestMapping("/api")
public class ConfigurationController {

    @Autowired
    private ConfigService configService;

    @GetMapping("/uploadconfig")
    public String checkUsernameAvailability(@RequestParam(value = "configid") String configid) {
        return configid+" UPLOADED SUCCESSFULLY";
    }

    @PostMapping("/config")
    public ResponseEntity<ConfigResponse> create(@RequestBody ConfigRequest request) {
        return ResponseEntity.ok(configService.create(request));
    }

    @GetMapping("/config/{id}")
    public ResponseEntity<ConfigResponse> get(@PathVariable Long id,
                                              @RequestParam(value = "version", required = false) Long version) {
        ConfigResponse response = (version == null)
                ? configService.getById(id)
                : configService.getByVersion(id, version);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/config/{id}")
    public ResponseEntity<ConfigResponse> update(@PathVariable Long id, @RequestBody ConfigRequest request) {
        return ResponseEntity.ok(configService.update(id, request));
    }

    @DeleteMapping("/config/{id}")
    public ResponseEntity<ApiResponse> delete(@PathVariable Long id) {
        configService.delete(id);
        return ResponseEntity.ok(new ApiResponse(true, "Config deleted"));
    }
}
