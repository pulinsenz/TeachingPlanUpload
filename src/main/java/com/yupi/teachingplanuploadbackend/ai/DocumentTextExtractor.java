package com.yupi.teachingplanuploadbackend.ai;

import com.yupi.teachingplanuploadbackend.enums.FileTypeEnum;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

@Component
public class DocumentTextExtractor {

    public String extract(File file, String originalName) throws Exception {
        FileTypeEnum fileType = FileTypeEnum.fromFilename(originalName);
        switch (fileType) {
            case PDF:
                return extractPdf(file);
            case DOCX:
                return extractDocx(file);
            case DOC:
                return extractDoc(file);
            default:
                throw new IllegalArgumentException("不支持的文件类型");
        }
    }

    private String extractPdf(File file) throws Exception {
        try (PDDocument document = PDDocument.load(file)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return normalize(stripper.getText(document));
        }
    }

    private String extractDocx(File file) throws Exception {
        try (InputStream in = new FileInputStream(file);
             XWPFDocument document = new XWPFDocument(in);
             XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {
            return normalize(extractor.getText());
        }
    }

    private String extractDoc(File file) throws Exception {
        try (InputStream in = new FileInputStream(file);
             HWPFDocument document = new HWPFDocument(in);
             WordExtractor extractor = new WordExtractor(document)) {
            return normalize(extractor.getText());
        }
    }

    private String normalize(String text) {
        if (!StringUtils.hasText(text)) {
            return "";
        }
        return text.replaceAll("\\s+", " ").trim();
    }
}
