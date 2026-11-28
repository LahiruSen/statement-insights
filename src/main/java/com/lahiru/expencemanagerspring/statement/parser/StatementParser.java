package com.lahiru.expencemanagerspring.statement.parser;

import com.lahiru.expencemanagerspring.statement.model.ParsedStatement;

public interface StatementParser {
    /** Quick check: does this text look like a statement this parser understands? */
    boolean supports(String text);

    /** Extract the statement period and every transaction. */
    ParsedStatement parse(String text);
}
