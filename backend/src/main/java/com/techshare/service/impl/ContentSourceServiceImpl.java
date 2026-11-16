package com.techshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.techshare.entity.ContentSource;
import com.techshare.mapper.ContentSourceMapper;
import com.techshare.service.ContentSourceService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContentSourceServiceImpl extends ServiceImpl<ContentSourceMapper, ContentSource> implements ContentSourceService {

    @Override
    public List<ContentSource> listEnabled() {
        return this.list(new LambdaQueryWrapper<ContentSource>()
                .eq(ContentSource::getStatus, 1)
                .orderByAsc(ContentSource::getSortNo)
                .orderByAsc(ContentSource::getSourceId));
    }
}
