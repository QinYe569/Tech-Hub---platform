package com.techshare.service.impl;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.techshare.entity.Article;
import com.techshare.service.PdfExportService;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * PDF 导出实现
 */
@Service
public class PdfExportServiceImpl implements PdfExportService {

    @Override
    public ByteArrayOutputStream exportArticle(Article article) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            String htmlContent = buildHtml(article);
            renderPdf(htmlContent, baos);
            return baos;
        } catch (Exception e) {
            throw new RuntimeException("PDF 生成失败: " + e.getMessage(), e);
        }
    }

    private String buildHtml(Article article) {
        String body = article.getContent() != null ? article.getContent() : "";
        // 如果是纯文本，转为段落
        if (article.getContentFormat() != null && article.getContentFormat() == 3) {
            body = "<p>" + body.replace("\n", "</p><p>") + "</p>";
        } else if (article.getContentFormat() != null && article.getContentFormat() == 2) {
            // 简单 Markdown 转 HTML（仅处理换行）
            body = "<p>" + body.replace("\n", "</p><p>") + "</p>";
        }

        return "<!DOCTYPE html><html><head><meta charset='UTF-8'/>" +
                "<style>" +
                "body { font-family: SimSun, '宋体', serif; font-size: 14px; line-height: 1.8; color: #333; padding: 40px; }" +
                "h1 { font-size: 24px; border-bottom: 2px solid #333; padding-bottom: 10px; }" +
                "h2 { font-size: 20px; border-bottom: 1px solid #ccc; padding-bottom: 8px; margin-top: 24px; }" +
                "h3 { font-size: 16px; margin-top: 20px; }" +
                "p { margin: 10px 0; text-indent: 2em; }" +
                "pre { background: #f5f5f5; padding: 12px; border-radius: 4px; overflow-x: auto; }" +
                "code { background: #f0f0f0; padding: 2px 6px; border-radius: 3px; font-size: 13px; }" +
                ".meta { color: #888; font-size: 12px; margin-bottom: 20px; }" +
                "table { border-collapse: collapse; width: 100%; }" +
                "td, th { border: 1px solid #ddd; padding: 8px; }" +
                "</style></head><body>" +
                "<h1>" + escape(article.getTitle()) + "</h1>" +
                "<div class='meta'>生成时间：" + java.time.LocalDateTime.now() + "</div>" +
                (article.getSummary() != null ? "<p><strong>摘要：</strong>" + escape(article.getSummary()) + "</p>" : "") +
                "<div>" + body + "</div>" +
                "</body></html>";
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    private void renderPdf(String html, OutputStream out) throws Exception {
        PdfRendererBuilder builder = new PdfRendererBuilder();
        builder.useFastMode();
        builder.withHtmlContent(html, null);
        builder.toStream(out);
        builder.run();
    }
}
