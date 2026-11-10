package com.techshare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.techshare.entity.UserBehavior;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Delete;

@Mapper
public interface UserBehaviorMapper extends BaseMapper<UserBehavior> {

    /**
     * 清空指定用户的行为日志
     */
    @Delete("DELETE FROM user_behavior WHERE user_id = #{userId}")
    int clearByUserId(@Param("userId") Long userId);
}
