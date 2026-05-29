package org.example.campustrade.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.campustrade.entity.User;
import org.example.campustrade.mapper.UserMapper;
import org.springframework.stereotype.Service;

/**
 * ClassName: UserService
 *
 * @Author 高宇
 * @Create 2026/5/22 15:25
 * @Version 1.0
 */
@Service
public class UserService extends ServiceImpl<UserMapper, User> {
}
