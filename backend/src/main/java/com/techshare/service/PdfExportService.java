package com.techshare.service;

import com.techshare.entity.Article;

import java.io.ByteArrayOutputStream;

public interface PdfExportService {

    /** 将文章导出为 PDF */
    ByteArrayOutputStream exportArticle(Article article);
}
