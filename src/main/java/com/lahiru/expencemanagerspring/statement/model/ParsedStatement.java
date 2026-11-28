package com.lahiru.expencemanagerspring.statement.model;

import java.time.LocalDate;
import java.util.List;

public record ParsedStatement(String sourceName, LocalDate periodStart, LocalDate periodEnd, List<Transaction> transactions) {
    public ParsedStatement{
        transactions = List.copyOf(transactions);
    }
}
