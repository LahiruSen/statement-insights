package com.lahiru.expencemanagerspring.statement.parser;

import com.lahiru.expencemanagerspring.statement.StatementParseException;
import com.lahiru.expencemanagerspring.statement.model.ParsedStatement;
import com.lahiru.expencemanagerspring.statement.model.Transaction;
import com.lahiru.expencemanagerspring.statement.model.TransactionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.MonthDay;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class CommBankCreditCardParser implements StatementParser {

    private static final String SOURCE = "COMMBANK_CREDIT_CARD";
    private static final String MONTHS = "Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec";

    // 25 Dec 2024 - 24 Jan 2025  (sometimes no space before the "-")
    private static final Pattern PERIOD = Pattern.compile(
            "Statement Period\\s+(\\d{1,2} (?:" + MONTHS + ") \\d{4})\\s*-\\s*(\\d{1,2} (?:" + MONTHS + ") \\d{4})");

    // date | description (lazy) | optional leading minus | amount | optional CR or trailing minus
    private static final Pattern TRANSACTION_LINE = Pattern.compile(
            "^\\s*(\\d{1,2} (?:" + MONTHS + "))\\s+(.+?)\\s+(-?)\\$?([\\d,]+\\.\\d{2})\\s*(CR|-)?\\s*$");

    private static final DateTimeFormatter FULL_DATE = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter DAY_MONTH = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH);

    @Override
    public boolean supports(String text) {
        return text.contains("commbank.com.au") && PERIOD.matcher(text).find();
    }

    @Override
    public ParsedStatement parse(String text) {
        Matcher period = PERIOD.matcher(text);
        if (!period.find()) {
            throw new StatementParseException("Could not find the statement period in this CommBank statement");
        }
        LocalDate periodStart = LocalDate.parse(period.group(1), FULL_DATE);
        LocalDate periodEnd = LocalDate.parse(period.group(2), FULL_DATE);

        List<Transaction> transactions = new ArrayList<>();
        for (String line : text.split("\\R")) {
            Matcher m = TRANSACTION_LINE.matcher(line);
            if (!m.matches()) {
                continue;
            }
            LocalDate date = resolveYear(m.group(1), periodEnd);
            String description = m.group(2).replaceAll("\\s+", " ").trim();
            BigDecimal amount = new BigDecimal(m.group(4).replace(",", ""));
            boolean isCredit = !m.group(3).isEmpty() || m.group(5) != null;

            transactions.add(new Transaction(date, description, amount,
                    isCredit ? TransactionType.CREDIT : TransactionType.DEBIT));
        }
        return new ParsedStatement(SOURCE, periodStart, periodEnd, transactions);
    }

    /** "28 Dec" in a statement ending 24 Jan 2025 means 28 Dec 2024. */
    static LocalDate resolveYear(String dayMonth, LocalDate periodEnd) {
        MonthDay md = MonthDay.parse(dayMonth, DAY_MONTH);
        LocalDate candidate = md.atYear(periodEnd.getYear());
        return candidate.isAfter(periodEnd) ? candidate.minusYears(1) : candidate;
    }
}
