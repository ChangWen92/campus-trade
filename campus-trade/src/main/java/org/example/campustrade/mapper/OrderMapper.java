package org.example.campustrade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.campustrade.entity.Order;

/**
 * ClassName: OrderMapper
 *
 * @Author 高宇
 * @Create 2026/5/22 16:53
 * @Version 1.0
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {
        }
