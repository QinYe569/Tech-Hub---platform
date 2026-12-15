package com.techshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 统一内容表（站内原创 + 外部聚合资源）
 */
@Data
@TableName("article")
public class Article {

    @TableId(type = IdType.AUTO)
    private Long articleId;

    /** 标题 */
    private String title;

    /** 摘要 */
    private String summary;

    /** 正文 */
    private String content;

    /** 正文格式：1 HTML，2 Markdown，3 纯文本 */
    private Integer contentFormat;

    /** 内容类型：1 站内原创，2 外部聚合 */
    private Integer contentType;

    /** 资源形态：1 全文入库，2 元数据+摘要+跳转原站 */
    private Integer resourceMode;

    /** 来源ID */
    private Long sourceId;

    /** 原文链接 */
    private String sourceUrl;

    /** 内容速览：链接型资源在详情页展示的要点解读，多行文本 */
    private String contentNote;

    /** 原文作者 */
    private String sourceAuthor;

    /** 原文发布时间 */
    private LocalDateTime sourcePublishTime;

    /** 采集/录入时间 */
    private LocalDateTime fetchTime;

    /** 去重键 */
    private String dedupeHash;

    /** 站内作者ID */
    private Long authorId;

    /** 审核状态：-1 草稿，0 待审核，1 审核通过，2 驳回 */
    private Integer status;

    /** 驳回理由 */
    private String rejectReason;

    /** 可见性：0 私密，1 公开 */
    private Integer visibility;

    /** 技术分类ID */
    private Long categoryId;

    /** 学习难度：1 入门，2 进阶，3 高阶 */
    private Integer difficulty;

    /** 平台精选：0 否，1 是 */
    private Integer isFeatured;

    /** 浏览量 */
    private Integer viewCount;

    /** 点赞数 */
    private Integer likeCount;

    /** 收藏数 */
    private Integer collectCount;

    /** 评论数 */
    private Integer commentCount;

    @TableLogic
    private Integer deleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
