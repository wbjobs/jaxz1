package com.innovativeintelli.configurationmgmt.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.innovativeintelli.configurationmgmt.model.ConfigHistory;

@Repository
public interface ConfigHistoryJpaRepository extends JpaRepository<ConfigHistory, Long> {

    List<ConfigHistory> findByConfigIdOrderByVersionDesc(Long configId);

    Optional<ConfigHistory> findByConfigIdAndVersion(Long configId, Integer version);
}
