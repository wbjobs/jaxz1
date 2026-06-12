package com.innovativeintelli.configurationmgmt.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.innovativeintelli.configurationmgmt.model.Config;

@Repository
public interface ConfigJpaRepository extends JpaRepository<Config, Long> {

    Optional<Config> findByConfigKey(String configKey);

    boolean existsByConfigKey(String configKey);
}
