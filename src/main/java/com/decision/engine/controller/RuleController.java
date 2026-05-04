package com.decision.engine.controller;

import com.decision.engine.model.Dtos.*;
import com.decision.engine.service.RuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class RuleController {

    private final RuleService ruleService;

    @PostMapping("/rules")
    public ResponseEntity<RuleResponse> createRule(@RequestBody CreateRuleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ruleService.createRule(request));
    }

    @GetMapping("/rules")
    public ResponseEntity<List<RuleResponse>> listRules() {
        return ResponseEntity.ok(ruleService.listRules());
    }

    @GetMapping("/rules/{id}")
    public ResponseEntity<RuleResponse> getRule(@PathVariable Long id) {
        return ResponseEntity.ok(ruleService.getRule(id));
    }

    @PutMapping("/rules/{id}")
    public ResponseEntity<RuleResponse> updateRule(@PathVariable Long id,
                                                   @RequestBody CreateRuleRequest request) {
        return ResponseEntity.ok(ruleService.updateRule(id, request));
    }

    @DeleteMapping("/rules/{id}")
    public ResponseEntity<Void> deleteRule(@PathVariable Long id) {
        ruleService.deleteRule(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/rules/{id}/toggle")
    public ResponseEntity<RuleResponse> toggleActive(@PathVariable Long id) {
        return ResponseEntity.ok(ruleService.toggleActive(id));
    }

    @PostMapping("/evaluate")
    public ResponseEntity<EvaluateResponse> evaluate(@RequestBody EvaluateRequest request) {
        return ResponseEntity.ok(ruleService.evaluate(request.getFacts()));
    }
}