package com.freshman.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.freshman.entity.User;
import com.freshman.mapper.UserMapper;
import com.freshman.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl
        extends ServiceImpl<UserMapper, User>
        implements UserService {
}
