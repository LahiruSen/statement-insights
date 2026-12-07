# Expense Manager

Spring Boot app that parses bank statement PDFs into transactions.
I'm a backend Java developer using this project to go deeper on Spring Boot.
Explain the "why" behind Spring concepts when relevant, and prefer guiding me
(hints first) over writing everything for me unless I ask for the full code.

## Stack
Java 21 · Spring Boot 4.2 (spring-boot-starter-webmvc) · Apache PDFBox 3 · Maven · JUnit 5 + AssertJ
Dev environment: WSL Ubuntu, IntelliJ IDEA.

## Structure (package by feature, then layer)
com.lahiru.expensemanager.statement
- PdfTextExtractor: PDFBox, sortByPosition=true
- StatementService: picks a parser from List<StatementParser>
- StatementParseException → 400 via GlobalExceptionHandler (ProblemDetail)
- model/: Transaction, TransactionType (DEBIT/CREDIT), ParsedStatement (records)
- parser/: StatementParser interface (Strategy), CommBankCreditCardParser (regex, infers year from statement period)
- web/: StatementController (POST /api/statements/parse, multipart "file"), StatementResponse DTO

## Conventions
- Records for immutable data, BigDecimal for money, constructor injection, no Lombok
- Parser tests use synthetic text blocks; never commit real statements (*.pdf is gitignored)

## Status
Done: parse CommBank credit card statements (test statement: 34 transactions, total debits 1629.14).
Next: @WebMvcTest controller test → JPA + H2 persistence → categorisation rules → monthly reports.