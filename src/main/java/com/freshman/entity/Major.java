package com.freshman.entity;

import com.baomidou.mybatisplus.annotation.*;

@TableName("majors")
public class Major {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String name;
    private String department;
    private String description;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
