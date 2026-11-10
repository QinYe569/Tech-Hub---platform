package com.techshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.techshare.entity.ContentSource;

import java.util.List;

public interface ContentSourceService extends IService<ContentSource> {

    List<ContentSource> listEnabled();
}
