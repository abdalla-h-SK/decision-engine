package com.decision.engine.model.ast;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@NoArgsConstructor
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class  AstNode {

    private NodeType type;
    private String field;
    private String value;
    private List<AstNode> children;

    public static AstNode field(String fieldName) {
        AstNode node = new AstNode();
        node.type = NodeType.FIELD;
        node.field = fieldName;
        return node;
    }

    public static AstNode value(String val) {
        AstNode node = new AstNode();
        node.type = NodeType.VALUE;
        node.value = val;
        return node;
    }

    public static AstNode operator(NodeType type, List<AstNode> children) {
        AstNode node = new AstNode();
        node.type = type;
        node.children = children;
        return node;
    }


    @Override
    public String toString() {
        if (type == NodeType.FIELD) return "FIELD(" + field + ")";
        if (type == NodeType.VALUE) return "VALUE(" + value + ")";
        return type + "(" + children + ")";
    }
}