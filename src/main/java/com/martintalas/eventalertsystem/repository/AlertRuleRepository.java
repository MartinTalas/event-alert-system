package com.martintalas.eventalertsystem.repository;

import com.martintalas.eventalertsystem.domain.model.AlertRule;
import com.martintalas.eventalertsystem.domain.model.EventCategory;
import com.martintalas.eventalertsystem.domain.model.EventSeverity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertRuleRepository extends JpaRepository<AlertRule, Long> {

    @Query("SELECT ar FROM AlertRule ar WHERE ar.enabled = true " +
            "AND ar.category = :category " +
            "AND (" +
            "   ar.minSeverity = com.martintalas.eventalertsystem.domain.model.EventSeverity.INFO OR " +
            "   (ar.minSeverity = com.martintalas.eventalertsystem.domain.model.EventSeverity.WARNING AND :severity IN (com.martintalas.eventalertsystem.domain.model.EventSeverity.WARNING, com.martintalas.eventalertsystem.domain.model.EventSeverity.CRITICAL)) OR " +
            "   (ar.minSeverity = com.martintalas.eventalertsystem.domain.model.EventSeverity.CRITICAL AND :severity = com.martintalas.eventalertsystem.domain.model.EventSeverity.CRITICAL)" +
            ")")
    List<AlertRule> findEnabledRulesByCategoryAndSeverity(
            @Param("category") EventCategory category,
            @Param("severity") EventSeverity severity
    );



    List<AlertRule> findByUserId(Long userId);

}