package com.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.library.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper —— 和 BookMapper 完全一样的模式
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
