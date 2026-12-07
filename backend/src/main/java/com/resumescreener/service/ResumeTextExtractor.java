package com.resumescreener.service;

import com.resumescreener.exception.InvalidDocumentException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;

@Service
public class ResumeTextExtractor {

    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of("pdf", "docx", "txt");

    public String extract(MultipartFile resume) {
        if (resume == null || resume.isEmpty()) {
            throw new InvalidDocumentException("Choose a non-empty PDF, DOCX, or TXT resume.");
        }

        String extension = extensionOf(resume.getOriginalFilename());
        if (!SUPPORTED_EXTENSIONS.contains(extension)) {
            throw new InvalidDocumentException("Only PDF, DOCX, and TXT resumes are supported.");
        }

        try {
            String text = switch (extension) {
                case "pdf" -> extractPdf(resume.getBytes());
                case "docx" -> extractDocx(resume.getInputStream());
                case "txt" -> new String(resume.getBytes(), StandardCharsets.UTF_8);
                default -> throw new InvalidDocumentException("Unsupported resume format.");
            };
            String normalised = normalise(text);
            if (!StringUtils.hasText(normalised)) {
                throw new InvalidDocumentException("No readable text was found. Use a text-based PDF, DOCX, or TXT file.");
            }
            return normalised;
        } catch (IOException exception) {
            throw new InvalidDocumentException("The resume could not be read. Verify that the file is not corrupted.", exception);
        }
    }

    private String extractPdf(byte[] content) throws IOException {
        try (PDDocument document = Loader.loadPDF(content)) {
            return new PDFTextStripper().getText(document);
        }
    }

    private String extractDocx(InputStream stream) throws IOException {
        try (XWPFDocument document = new XWPFDocument(stream);
             XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {
            return extractor.getText();
        }
    }

    private String extensionOf(String filename) {
        String cleaned = StringUtils.cleanPath(filename == null ? "" : filename);
        int separator = cleaned.lastIndexOf('.');
        return separator == -1 ? "" : cleaned.substring(separator + 1).toLowerCase(Locale.ROOT);
    }

    private String normalise(String content) {
        return content.replace('\u0000', ' ')
                .replaceAll("[\\t\\x0B\\f\\r ]+", " ")
                .replaceAll("\\n{3,}", "\\n\\n")
                .trim();
    }
}
