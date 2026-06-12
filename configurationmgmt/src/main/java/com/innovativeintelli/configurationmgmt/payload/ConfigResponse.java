package com.innovativeintelli.configurationmgmt.payload;

public class ConfigResponse {

    private Long id;
    private String key;
    private String value;
    private Long version;

    public ConfigResponse() {
    }

    public ConfigResponse(Long id, String key, String value, Long version) {
        this.id = id;
        this.key = key;
        this.value = value;
        this.version = version;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
