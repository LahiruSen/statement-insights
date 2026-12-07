package com.lahiru.expencemanagerspring.statement.web;

import com.lahiru.expencemanagerspring.statement.StatementParseException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(StatementParseException.class)
    public ProblemDetail handleParse(StatementParseException e){
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ProblemDetail handleTooLarge(MaxUploadSizeExceededException e){
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONTENT_TOO_LARGE, "file is too large");
    }

}
