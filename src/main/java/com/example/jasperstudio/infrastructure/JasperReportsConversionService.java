package com.example.jasperstudio.infrastructure;

import com.example.jasperstudio.app.JrxmlConversionService;
import com.example.jasperstudio.domain.ConversionResult;
import com.example.jasperstudio.exception.ConversionException;
import com.example.jasperstudio.exception.InvalidJrxmlException;
import net.sf.jasperreports.engine.DefaultJasperReportsContext;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRPropertiesUtil;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.util.JRLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Locale;

@Service
public class JasperReportsConversionService implements JrxmlConversionService {
    private static final Logger log = LoggerFactory.getLogger(JasperReportsConversionService.class);
    private static final String JAVA_SOURCE_PROPERTY = "net.sf.jasperreports.compiler.java.source";
    private static final String JAVA_TARGET_PROPERTY = "net.sf.jasperreports.compiler.java.target";

    private final String javaSourceVersion;
    private final String javaTargetVersion;

    public JasperReportsConversionService(
            @Value("${app.jasper.java-source:1.8}") String javaSourceVersion,
            @Value("${app.jasper.java-target:1.8}") String javaTargetVersion
    ) {
        this.javaSourceVersion = javaSourceVersion;
        this.javaTargetVersion = javaTargetVersion;
    }

    @Override
    public ConversionResult convertInParentDirectory(Path jrxmlFilePath) {
        validateJrxmlFile(jrxmlFilePath);

        Path finalOutputDirectory = resolveOutputDirectory(jrxmlFilePath);
        Path outputFile = finalOutputDirectory.resolve(toJasperName(jrxmlFilePath.getFileName().toString()));

        try {
            Files.createDirectories(finalOutputDirectory);
            configureCompilerProperties();
            JasperCompileManager.compileReportToFile(jrxmlFilePath.toString(), outputFile.toString());
            // Validate generated report is loadable before returning success.
            JRLoader.loadObjectFromFile(outputFile.toString());
            log.info("Converted {} -> {}", jrxmlFilePath, outputFile);
            return new ConversionResult(
                    jrxmlFilePath.toAbsolutePath().toString(),
                    outputFile.toAbsolutePath().toString(),
                    true,
                    "Compilation successful",
                    Instant.now()
            );
        } catch (JRException e) {
            throw new InvalidJrxmlException("Invalid JRXML or Jasper compilation error: " + e.getMessage(), e);
        } catch (IOException e) {
            throw new ConversionException("Unable to create output directory: " + finalOutputDirectory, e);
        }
    }

    private void configureCompilerProperties() {
        JRPropertiesUtil properties = JRPropertiesUtil.getInstance(DefaultJasperReportsContext.getInstance());
        properties.setProperty(JAVA_SOURCE_PROPERTY, javaSourceVersion);
        properties.setProperty(JAVA_TARGET_PROPERTY, javaTargetVersion);
    }

    private void validateJrxmlFile(Path jrxmlPath) {
        if (jrxmlPath == null) {
            throw new InvalidJrxmlException("Input path cannot be null");
        }
        if (!Files.exists(jrxmlPath)) {
            throw new InvalidJrxmlException("Input file does not exist: " + jrxmlPath);
        }
        if (!Files.isRegularFile(jrxmlPath) || !isJrxml(jrxmlPath)) {
            throw new InvalidJrxmlException("Input file must have .jrxml extension: " + jrxmlPath);
        }
    }

    private Path resolveOutputDirectory(Path inputFilePath) {
        Path parent = inputFilePath.getParent();
        return parent == null ? Path.of(".") : parent;
    }

    private boolean isJrxml(Path path) {
        return path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".jrxml");
    }

    private String toJasperName(String fileName) {
        int extensionIndex = fileName.toLowerCase(Locale.ROOT).lastIndexOf(".jrxml");
        return fileName.substring(0, extensionIndex) + ".jasper";
    }
}
