package com.lahiru.expencemanagerspring.statement.web;

import com.lahiru.expencemanagerspring.statement.StatementParseException;
import com.lahiru.expencemanagerspring.statement.StatementService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/statements")
public class StatementController {

    private StatementService statementService;

    public StatementController(StatementService statementService){
        this.statementService = statementService;
    }

    @PostMapping(value = "/parse", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public StatementResponse parse(@RequestParam("file") MultipartFile file) throws IOException {
        if(file.isEmpty()){
            throw new StatementParseException("Uploaded file is empty.");
        }

        return StatementResponse.from(statementService.parse(file.getBytes()));

    }
}
