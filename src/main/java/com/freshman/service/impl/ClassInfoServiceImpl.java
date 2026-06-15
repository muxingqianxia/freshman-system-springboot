package com.freshman.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.freshman.entity.ClassInfo;
import com.freshman.mapper.ClassInfoMapper;
import com.freshman.service.ClassInfoService;
import org.springframework.stereotype.Service;

@Service
public class ClassInfoServiceImpl
        extends ServiceImpl<ClassInfoMapper, ClassInfo>
        implements ClassInfoService {
}
