package com.decision.engine.model.ast;

public enum NodeType {
    AND,
    OR,
    NOT,

    EQUALS,
    NOT_EQUALS,
    GREATER_THAN,
    LESS_THAN,
    GREATER_THAN_OR_EQUAL,
    LESS_THAN_OR_EQUAL,
    CONTAINS,
    IN,

    FIELD,
    VALUE
}
