package com.innovativeintelli.configurationmgmt.model;

import com.innovativeintelli.configurationmgmt.model.audit.DateAudit;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Entity
@Table(name = "config_items", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"config_key"})
})
public class ConfigItem extends DateAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Column(name = "config_key", nullable = false)
    private String configKey;

    @NotBlank
    @Size(max = 1000)
    @Column(name = "config_value", nullable = false)
    private String configValue;

    @Size(max = 255)
    private String description;

    @Size(max = 50)
    private String category;

    public ConfigItem() {
    }

    public ConfigItem(String configKey, String configValue, String description, String category) {
        this.configKey = configKey;
        this.configValue = configValue;
        this.description = description;
        this.category = category;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getConfigKey() {
        return configKey;
    }

    public void setConfigKey(String configKey) {
        this.configKey = configKey;
    }

    public String getConfigValue() {
        return configValue;
    }

    public void setConfigValue(String configValue) {
        this.configValue = configValue;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
