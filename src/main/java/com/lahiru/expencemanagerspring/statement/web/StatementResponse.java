package com.lahiru.expencemanagerspring.statement.web;

import com.lahiru.expencemanagerspring.statement.model.ParsedStatement;
import com.lahiru.expencemanagerspring.statement.model.Transaction;
import com.lahiru.expencemanagerspring.statement.model.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record StatementResponse(String source, LocalDate periodStart, LocalDate periodEnd, int transactionCount,
                                BigDecimal totalDebits, BigDecimal totalCredits, List<Transaction> transactions) {
    public static StatementResponse from(ParsedStatement s){
        return new StatementResponse(
                s.sourceName(),
                s.periodStart(),
                s.periodEnd(),
                s.transactions().size(),
                sum(s.transactions(), TransactionType.DEBIT),
                sum(s.transactions(), TransactionType.CREDIT),
                s.transactions()
                );
    }

    private static BigDecimal sum(List<Transaction> transactions, TransactionType type){
        return transactions.stream()
                .filter(t -> t.type() == type)
                .map(Transaction::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }



}
