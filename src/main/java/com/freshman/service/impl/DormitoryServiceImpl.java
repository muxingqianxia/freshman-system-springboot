package com.freshman.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.freshman.entity.Dormitory;
import com.freshman.mapper.DormitoryMapper;
import com.freshman.service.DormitoryService;
import org.springframework.stereotype.Service;

@Service
public class DormitoryServiceImpl
        extends ServiceImpl<DormitoryMapper, Dormitory>
        implements DormitoryService {
}
