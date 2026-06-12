package com.innovativeintelli.configurationmgmt.repository;

import com.innovativeintelli.configurationmgmt.model.Config;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConfigRepository extends JpaRepository<Config, Long> {
}
