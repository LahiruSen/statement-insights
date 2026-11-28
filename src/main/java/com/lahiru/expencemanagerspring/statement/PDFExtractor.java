package com.lahiru.expencemanagerspring.statement;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class PDFExtractor {
    public String extractText(byte[] pdfBytes){
        try(PDDocument document = Loader.loadPDF(pdfBytes)){
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            return stripper.getText(document);
        } catch(IOException e){
            throw new StatementParseException("could not read the pdf.", e);

        }

    }


}
