package com.lahiru.expencemanagerspring.statement.parser;

import com.lahiru.expencemanagerspring.statement.StatementParseException;
import com.lahiru.expencemanagerspring.statement.model.ParsedStatement;
import com.lahiru.expencemanagerspring.statement.model.Transaction;
import com.lahiru.expencemanagerspring.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CommBankCreditCardParserTest {

    private final CommBankCreditCardParser parser = new CommBankCreditCardParser();

    private static final String SAMPLE = """
            Your Statement
            Statement Period 25 Dec 2024 - 24 Jan 2025
            Opening balance at 25 Dec $0.00
            Visit commbank.com.au/paymycard
            Transactions
            Date Transaction Details Amount (A$)
            28 Dec Aldi Stores - Kilburn Kilburn 98.01
            31 Dec Guzman Y Gomez Adelaide 39.45
            12 Jan Curiositystream Silver Spring 17.90
            ##0000 10.99US DOLLAR
            12 Jan Intnl Transaction Fee 0.63
            15 Jan Payment Received, Thank You 1,200.00-
            20 Jan Refund Some Store 15.00 CR
            Interest charged on purchases Purchase Rate 20.990%p.a. 0.00
            Afterpay Afterpay.Com Aus 29.04 16 Jan 2025
            """;

    @Test
    void recognisesCommBankStatements() {
        assertThat(parser.supports(SAMPLE)).isTrue();
        assertThat(parser.supports("Some other bank statement")).isFalse();
    }

    @Test
    void readsStatementPeriod() {
        ParsedStatement s = parser.parse(SAMPLE);
        assertThat(s.periodStart()).isEqualTo(LocalDate.of(2024, 12, 25));
        assertThat(s.periodEnd()).isEqualTo(LocalDate.of(2025, 1, 24));
    }

    @Test
    void extractsOnlyTransactionLines() {
        assertThat(parser.parse(SAMPLE).transactions()).hasSize(6);
    }

    @Test
    void parsesFieldsAndInfersYearAcrossNewYear() {
        var txns = parser.parse(SAMPLE).transactions();
        Transaction first = txns.getFirst();
        assertThat(first.date()).isEqualTo(LocalDate.of(2024, 12, 28));
        assertThat(first.description()).isEqualTo("Aldi Stores - Kilburn Kilburn");
        assertThat(first.amount()).isEqualByComparingTo("98.01");
        assertThat(first.type()).isEqualTo(TransactionType.DEBIT);
        assertThat(txns.get(2).date()).isEqualTo(LocalDate.of(2025, 1, 12));
    }

    @Test
    void detectsCreditsAndThousandSeparators() {
        var txns = parser.parse(SAMPLE).transactions();
        assertThat(txns.get(4).amount()).isEqualByComparingTo(new BigDecimal("1200.00"));
        assertThat(txns.get(4).type()).isEqualTo(TransactionType.CREDIT);
        assertThat(txns.get(5).type()).isEqualTo(TransactionType.CREDIT);
    }

    @Test
    void failsClearlyWithoutPeriod() {
        assertThatThrownBy(() -> parser.parse("commbank.com.au but no period"))
                .isInstanceOf(StatementParseException.class);
    }
}