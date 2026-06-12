package com.innovativeintelli.configurationmgmt.repository;

import com.innovativeintelli.configurationmgmt.model.ConfigItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConfigItemRepository extends JpaRepository<ConfigItem, Long> {

    Optional<ConfigItem> findByConfigKey(String configKey);

    List<ConfigItem> findByCategory(String category);

    Boolean existsByConfigKey(String configKey);
}
