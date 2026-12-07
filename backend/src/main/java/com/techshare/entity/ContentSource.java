package com.techshare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 内容源字典表
 */
@Data
@TableName("content_source")
public class ContentSource {

    @TableId(type = IdType.AUTO)
    private Long sourceId;

    /** 来源名称 */
    private String sourceName;

    /** 来源主域名 */
    private String sourceDomain;

    /** 来源类型：1 技术社区，2 官方文档，3 其他 */
    private Integer sourceType;

    /** 来源站点首页 */
    private String baseUrl;

    /** 来源站内检索链接模板，用 {keyword} 占位，例如 https://so.csdn.net/so/search?q={keyword} */
    private String searchUrl;

    /** 来源图标地址 */
    private String icon;

    /** 来源描述 */
    private String description;

    /** 排序号 */
    private Integer sortNo;

    /** 是否允许自动抓取 */
    private Integer allowAutoFetch;

    /** 合规说明 */
    private String policyNote;

    /** 状态：0 停用，1 启用 */
    private Integer status;

    private LocalDateTime createTime;
}
