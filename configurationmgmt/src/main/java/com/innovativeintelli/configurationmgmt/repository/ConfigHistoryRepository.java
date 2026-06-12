package com.innovativeintelli.configurationmgmt.repository;

import com.innovativeintelli.configurationmgmt.model.ConfigHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConfigHistoryRepository extends JpaRepository<ConfigHistory, Long> {

    Optional<ConfigHistory> findByConfigIdAndVersion(Long configId, Long version);
}
