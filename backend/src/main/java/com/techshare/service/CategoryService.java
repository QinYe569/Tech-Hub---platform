package com.techshare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.techshare.entity.Category;

import java.util.List;

public interface CategoryService extends IService<Category> {

    List<Category> listEnabled();
}
