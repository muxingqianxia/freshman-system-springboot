package com.freshman.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.freshman.entity.Student;
import com.freshman.mapper.StudentMapper;
import com.freshman.service.StudentService;
import org.springframework.stereotype.Service;

@Service
public class StudentServiceImpl
        extends ServiceImpl<StudentMapper, Student>
        implements StudentService {
}
