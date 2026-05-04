package com.decision.engine.repository;

import com.decision.engine.model.Rule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RuleRepository extends JpaRepository<Rule, Long> {
    List<Rule> findByActiveTrueOrderByPriorityDesc();
    Optional<Rule> findByName(String name);
}