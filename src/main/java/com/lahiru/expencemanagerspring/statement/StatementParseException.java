package com.lahiru.expencemanagerspring.statement;

public class StatementParseException extends RuntimeException {
    public StatementParseException(String message) {
        super(message);
    }

    public StatementParseException(String message, Throwable cause){
        super(message, cause);
    }
}
