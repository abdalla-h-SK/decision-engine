package com.decision.engine.service;

import com.decision.engine.model.ast.AstNode;
import com.decision.engine.model.ast.NodeType;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Component
public class AstEvaluator {

    public boolean evaluate(AstNode node, Map<String, String> facts) {
        if (node == null) {
            throw new IllegalArgumentException("AST node cannot be null");
        }

        return switch (node.getType()) {

            case AND -> {
                assertChildren(node, 2);
                yield node.getChildren().stream()
                        .allMatch(child -> evaluate(child, facts));
            }

            case OR -> {
                assertChildren(node, 2);
                yield node.getChildren().stream()
                        .anyMatch(child -> evaluate(child, facts));
            }

            case NOT -> {
                assertChildren(node, 1);
                yield !evaluate(node.getChildren().get(0), facts);
            }

            case EQUALS -> {
                String[] operands = extractOperands(node, facts);
                yield operands[0].equalsIgnoreCase(operands[1]);
            }

            case NOT_EQUALS -> {
                String[] operands = extractOperands(node, facts);
                yield !operands[0].equalsIgnoreCase(operands[1]);
            }

            case GREATER_THAN -> {
                double[] nums = extractNumbers(node, facts);
                yield nums[0] > nums[1];
            }

            case LESS_THAN -> {
                double[] nums = extractNumbers(node, facts);
                yield nums[0] < nums[1];
            }

            case GREATER_THAN_OR_EQUAL -> {
                double[] nums = extractNumbers(node, facts);
                yield nums[0] >= nums[1];
            }

            case LESS_THAN_OR_EQUAL -> {
                double[] nums = extractNumbers(node, facts);
                yield nums[0] <= nums[1];
            }

            case CONTAINS -> {
                String[] operands = extractOperands(node, facts);
                yield operands[0].toLowerCase().contains(operands[1].toLowerCase());
            }

            case IN -> {
                String[] operands = extractOperands(node, facts);
                // value node holds comma-separated list e.g. "EG,US,UK"
                List<String> allowed = Arrays.stream(operands[1].split(","))
                        .map(String::trim)
                        .toList();
                yield allowed.contains(operands[0]);
            }

            default ->
                    throw new IllegalStateException("Leaf node FIELD/VALUE cannot be evaluated directly: " + node.getType());
        };
    }


    private void assertChildren(AstNode node, int min) {
        if (node.getChildren() == null || node.getChildren().size() < min) {
            throw new IllegalArgumentException(
                    node.getType() + " requires at least " + min + " child node(s)");
        }
    }

    private String[] extractOperands(AstNode node, Map<String, String> facts) {
        assertChildren(node, 2);
        AstNode left = node.getChildren().get(0);
        AstNode right = node.getChildren().get(1);
        return new String[]{resolveValue(left, facts), resolveValue(right, facts)};
    }

    private double[] extractNumbers(AstNode node, Map<String, String> facts) {
        String[] operands = extractOperands(node, facts);
        try {
            return new double[]{Double.parseDouble(operands[0]), Double.parseDouble(operands[1])};
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Numeric comparison requires numeric values, got: " + Arrays.toString(operands));
        }
    }

    private String resolveValue(AstNode node, Map<String, String> facts) {
        if (node.getType() == NodeType.FIELD) {
            String fieldValue = facts.get(node.getField());
            if (fieldValue == null) {
                throw new IllegalArgumentException(
                        "Missing fact for field: '" + node.getField() + "'");
            }
            return fieldValue;
        } else if (node.getType() == NodeType.VALUE) {
            return node.getValue();
        }
        throw new IllegalArgumentException("Expected FIELD or VALUE node, got: " + node.getType());
    }
}
