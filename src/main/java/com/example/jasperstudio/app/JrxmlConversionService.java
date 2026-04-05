package com.example.jasperstudio.app;

import com.example.jasperstudio.domain.ConversionResult;

import java.nio.file.Path;

public interface JrxmlConversionService {
    ConversionResult convertInParentDirectory(Path jrxmlFilePath);
}
