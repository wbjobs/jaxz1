package com.innovativeintelli.configurationmgmt.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.innovativeintelli.configurationmgmt.model.ConfigItem;


public interface ConfigItemRepository extends JpaRepository<ConfigItem, Long> {

    Optional<ConfigItem> findByConfigKey(String configKey);

    Boolean existsByConfigKey(String configKey);
}
