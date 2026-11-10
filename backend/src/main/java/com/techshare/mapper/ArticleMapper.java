package com.techshare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.techshare.entity.Article;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ArticleMapper extends BaseMapper<Article> {
}
