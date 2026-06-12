package com.innovativeintelli.configurationmgmt.model;

import com.innovativeintelli.configurationmgmt.model.listener.ConfigHistoryListener;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.PostLoad;
import javax.persistence.Table;
import javax.persistence.Transient;

/**
 * A single key/value configuration entry. {@code version} is a plain business
 * counter (not JPA optimistic locking): it starts at 1 on create and is bumped on
 * every update by the service layer. Each change is snapshotted into
 * {@code config_history} by {@link ConfigHistoryListener}.
 *
 * <p>{@code key} and {@code value} are SQL reserved words, hence the explicit
 * {@code config_key} / {@code config_value} column names.</p>
 */
@Entity
@Table(name = "config")
@EntityListeners(ConfigHistoryListener.class)
public class Config {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "config_key", nullable = false, unique = true)
    private String key;

    @Column(name = "config_value", length = 4000)
    private String value;

    @Column(nullable = false)
    private Long version;

    /** Value as loaded from the DB, used by the listener to record the "old value" on update. */
    @Transient
    private String previousValue;

    @Transient
    private Long previousVersion;

    public Config() {
    }

    public Config(String key, String value) {
        this.key = key;
        this.value = value;
    }

    @PostLoad
    private void snapshot() {
        this.previousValue = this.value;
        this.previousVersion = this.version;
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

    public String getPreviousValue() {
        return previousValue;
    }

    public Long getPreviousVersion() {
        return previousVersion;
    }
}
