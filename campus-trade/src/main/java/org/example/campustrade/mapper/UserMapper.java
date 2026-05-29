package org.example.campustrade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.campustrade.entity.User;

/**
 * ClassName: UserMapper
 *
 * @Author 高宇
 * @Create 2026/5/22 15:24
 * @Version 1.0
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

}
