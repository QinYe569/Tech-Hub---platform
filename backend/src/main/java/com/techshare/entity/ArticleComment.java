package com.techshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文章评论表
 */
@Data
@TableName("article_comment")
public class ArticleComment {

    @TableId(type = IdType.AUTO)
    private Long commentId;

    private Long articleId;

    private Long userId;

    /** 评论内容 */
    private String content;

    /** 状态：0 待审核，1 正常，2 已屏蔽 */
    private Integer status;

    @TableLogic
    private Integer deleted;

    private LocalDateTime createTime;
}
