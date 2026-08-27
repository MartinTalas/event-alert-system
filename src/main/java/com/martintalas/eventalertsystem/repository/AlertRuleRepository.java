package com.martintalas.eventalertsystem.repository;

import com.martintalas.eventalertsystem.domain.model.AlertRule;
import com.martintalas.eventalertsystem.domain.model.EventCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertRuleRepository extends JpaRepository<AlertRule, Long> {

    @Query("SELECT ar FROM AlertRule ar WHERE ar.enabled = true AND ar.category = :category")
    List<AlertRule> findEnabledRulesByCategory(@Param("category") EventCategory category);

    List<AlertRule> findByUserId(Long userId);

}