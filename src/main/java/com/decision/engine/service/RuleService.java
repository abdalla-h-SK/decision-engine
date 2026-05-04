package com.decision.engine.service;

import com.decision.engine.exception.RuleNotFoundException;
import com.decision.engine.model.Dtos.*;
import com.decision.engine.model.Rule;
import com.decision.engine.model.ast.AstNode;
import com.decision.engine.repository.RuleRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class RuleService {

    private final RuleRepository ruleRepository;
    private final AstEvaluator astEvaluator;
    private final ObjectMapper objectMapper;

    public RuleService(RuleRepository ruleRepository, AstEvaluator astEvaluator, ObjectMapper objectMapper) {
        this.ruleRepository = ruleRepository;
        this.astEvaluator = astEvaluator;
        this.objectMapper = objectMapper;
    }

    public RuleResponse createRule(CreateRuleRequest request) {
        Rule rule = new Rule();
        rule.setName(request.getName());
        rule.setDescription(request.getDescription());
        rule.setConditionAst(serializeAst(request.getCondition()));
        rule.setOutcome(request.getOutcome());
        rule.setPriority(request.getPriority());
        rule.setActive(true);

        Rule saved = ruleRepository.save(rule);
        return toResponse(saved);
    }

    public RuleResponse getRule(Long id) {
        Rule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new RuleNotFoundException("Rule not found with id: " + id));
        return toResponse(rule);
    }

    public List<RuleResponse> listRules() {
        return ruleRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public RuleResponse updateRule(Long id, CreateRuleRequest request) {
        Rule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new RuleNotFoundException("Rule not found with id: " + id));

        rule.setName(request.getName());
        rule.setDescription(request.getDescription());
        rule.setConditionAst(serializeAst(request.getCondition()));
        rule.setOutcome(request.getOutcome());
        rule.setPriority(request.getPriority());

        return toResponse(ruleRepository.save(rule));
    }

    public void deleteRule(Long id) {
        if (!ruleRepository.existsById(id)) {
            throw new RuleNotFoundException("Rule not found with id: " + id);
        }
        ruleRepository.deleteById(id);
    }

    public RuleResponse toggleActive(Long id) {
        Rule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new RuleNotFoundException("Rule not found with id: " + id));
        rule.setActive(!rule.isActive());
        return toResponse(ruleRepository.save(rule));
    }

    public EvaluateResponse evaluate(Map<String, String> facts) {
        List<Rule> activeRules = ruleRepository.findByActiveTrueOrderByPriorityDesc();

        List<RuleMatchDetail> details = new ArrayList<>();
        Rule firstMatch = null;

        for (Rule rule : activeRules) {
            AstNode ast = deserializeAst(rule.getConditionAst());
            boolean matched = false;

            try {
                matched = astEvaluator.evaluate(ast, facts);
            } catch (Exception e) {
                // skip broken rules but still log them in details
            }

            details.add(new RuleMatchDetail(rule.getId(), rule.getName(), matched, matched ? rule.getOutcome() : null));

            if (matched && firstMatch == null) {
                firstMatch = rule;
            }
        }

        EvaluateResponse response = new EvaluateResponse();
        response.setDetails(details);

        if (firstMatch != null) {
            response.setMatched(true);
            response.setOutcome(firstMatch.getOutcome());
            response.setMatchedRuleName(firstMatch.getName());
            response.setMatchedRuleId(firstMatch.getId());
        } else {
            response.setMatched(false);
            response.setOutcome("NO_MATCH");
        }

        return response;
    }


    private String serializeAst(AstNode node) {
        try {
            return objectMapper.writeValueAsString(node);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Invalid AST structure: " + e.getMessage());
        }
    }

    private AstNode deserializeAst(String json) {
        try {
            return objectMapper.readValue(json, AstNode.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to parse stored AST: " + e.getMessage());
        }
    }

    private RuleResponse toResponse(Rule rule) {
        RuleResponse response = new RuleResponse();
        response.setId(rule.getId());
        response.setName(rule.getName());
        response.setDescription(rule.getDescription());
        response.setCondition(deserializeAst(rule.getConditionAst()));
        response.setOutcome(rule.getOutcome());
        response.setPriority(rule.getPriority());
        response.setActive(rule.isActive());
        response.setCreatedAt(rule.getCreatedAt());
        return response;
    }
}