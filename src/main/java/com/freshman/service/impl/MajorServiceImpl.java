package com.freshman.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.freshman.entity.Major;
import com.freshman.mapper.MajorMapper;
import com.freshman.service.MajorService;
import org.springframework.stereotype.Service;

@Service
public class MajorServiceImpl
        extends ServiceImpl<MajorMapper, Major>
        implements MajorService {
}
