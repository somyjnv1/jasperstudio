package com.example.jasperstudio.api;

import com.example.jasperstudio.app.JrxmlConversionService;
import com.example.jasperstudio.domain.ConversionResult;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.Path;

@RestController
@RequestMapping("/api/v1/conversions")
public class ConversionController {
    private static final Logger log = LoggerFactory.getLogger(ConversionController.class);

    private final JrxmlConversionService conversionService;

    public ConversionController(JrxmlConversionService conversionService) {
        this.conversionService = conversionService;
    }

    @PostMapping(path = "/convert", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ConversionResult convert(@Valid @RequestBody ConvertRequest request) {
        Path jrxmlPath = Path.of(request.getJrxmlPath());
        log.info("REST conversion request. jrxmlPath={}", jrxmlPath);
        return conversionService.convertInParentDirectory(jrxmlPath);
    }
}
