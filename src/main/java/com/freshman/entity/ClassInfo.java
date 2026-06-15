package com.freshman.entity;

import com.baomidou.mybatisplus.annotation.*;

@TableName("classes")
public class ClassInfo {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer majorId;
    private String name;
    private String description;
    @TableField(exist = false)
    private Major major;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getMajorId() { return majorId; }
    public void setMajorId(Integer majorId) { this.majorId = majorId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Major getMajor() { return major; }
    public void setMajor(Major major) { this.major = major; }
}
