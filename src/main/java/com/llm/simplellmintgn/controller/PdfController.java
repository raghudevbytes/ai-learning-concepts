
package com.llm.simplellmintgn.controller;

import com.llm.simplellmintgn.model.PdfIngestionResponse;
import com.llm.simplellmintgn.service.PdfIngestionService;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/documents")
public class PdfController {

    private final PdfIngestionService pdfIngestionService;

    public PdfController(
            PdfIngestionService pdfIngestionService) {

        this.pdfIngestionService = pdfIngestionService;
    }

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public PdfIngestionResponse upload(
            @RequestParam("file") MultipartFile file) {

        return pdfIngestionService.ingest(file);
    }
}
