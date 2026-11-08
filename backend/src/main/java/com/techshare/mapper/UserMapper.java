package com.techshare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.techshare.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
