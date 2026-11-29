package com.lahiru.expencemanagerspring.statement;

import com.lahiru.expencemanagerspring.statement.model.ParsedStatement;
import com.lahiru.expencemanagerspring.statement.parser.StatementParser;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StatementService {

    private final List<StatementParser> statementParsers;
    private final PDFExtractor pdfExtractor;

    public StatementService(List<StatementParser>  statementParsers, PDFExtractor pdfExtractor) {
        this.statementParsers = statementParsers;
        this.pdfExtractor = pdfExtractor;
    }

    public ParsedStatement parse(byte[] pdfBytes){
        String pdfText = pdfExtractor.extractText(pdfBytes);

        StatementParser parser = statementParsers.stream().filter(p -> p.supports(pdfText))
                .findFirst()
                .orElseThrow(() -> new StatementParseException("Unsupported statement format"));

        return parser.parse(pdfText);

    }
}
