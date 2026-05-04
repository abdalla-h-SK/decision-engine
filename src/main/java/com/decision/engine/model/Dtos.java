package com.decision.engine.model;

import com.decision.engine.model.ast.AstNode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.List;

public class Dtos {

    @Getter @Setter
    public static class CreateRuleRequest {
        private String name;
        private String description;
        private AstNode condition;   // the AST tree
        private String outcome;
        private int priority = 0;
    }

    @Getter @Setter
    public static class RuleResponse {
        private Long id;
        private String name;
        private String description;
        private AstNode condition;
        private String outcome;
        private int priority;
        private boolean active;
        private LocalDateTime createdAt;
    }

    @Getter @Setter
    public static class EvaluateRequest {
        private Map<String, String> facts;
    }

    @Getter @Setter
    public static class EvaluateResponse {
        private boolean matched;
        private String outcome;
        private String matchedRuleName;
        private Long matchedRuleId;
        private List<RuleMatchDetail> details;
    }

    @Getter @Setter @NoArgsConstructor
    public static class RuleMatchDetail {
        private Long ruleId;
        private String ruleName;
        private boolean matched;
        private String outcome;

        public RuleMatchDetail(Long ruleId, String ruleName, boolean matched, String outcome) {
            this.ruleId = ruleId;
            this.ruleName = ruleName;
            this.matched = matched;
            this.outcome = outcome;
        }
    }
}