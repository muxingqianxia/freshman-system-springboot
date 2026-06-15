package com.freshman.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.freshman.entity.Building;
import com.freshman.mapper.BuildingMapper;
import com.freshman.service.BuildingService;
import org.springframework.stereotype.Service;

@Service
public class BuildingServiceImpl
        extends ServiceImpl<BuildingMapper, Building>
        implements BuildingService {
}
