package com.innovativeintelli.configurationmgmt.model.listener;

import com.innovativeintelli.configurationmgmt.model.Config;
import com.innovativeintelli.configurationmgmt.service.ConfigHistoryRecorder;
import com.innovativeintelli.configurationmgmt.util.ApplicationContextProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.persistence.PostPersist;
import javax.persistence.PostUpdate;

/**
 * JPA entity listener that writes a {@link com.innovativeintelli.configurationmgmt.model.ConfigHistory}
 * row whenever a {@link Config} is created or updated. The callbacks fire after the INSERT/UPDATE SQL
 * has run; the actual history insert is delegated to {@link ConfigHistoryRecorder} (a Spring bean fetched
 * via {@link ApplicationContextProvider}) which runs in its own transaction.
 */
public class ConfigHistoryListener {

    @PostPersist
    public void onCreate(Config config) {
        record(config, config.getVersion(), null, config.getValue());
    }

    @PostUpdate
    public void onUpdate(Config config) {
        record(config, config.getVersion(), config.getPreviousValue(), config.getValue());
    }

    private void record(Config config, Long version, String oldValue, String newValue) {
        ConfigHistoryRecorder recorder = ApplicationContextProvider.getBean(ConfigHistoryRecorder.class);
        if (recorder == null) {
            // Context not ready (e.g. during startup); skip rather than fail the write.
            return;
        }
        recorder.record(config.getId(), version, oldValue, newValue, currentUser());
    }

    private String currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return "system";
        }
        return auth.getName();
    }
}
