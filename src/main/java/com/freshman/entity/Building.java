package com.freshman.entity;

import com.baomidou.mybatisplus.annotation.*;

@TableName("buildings")
public class Building {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String name;
    private Integer floors;
    private String description;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getFloors() { return floors; }
    public void setFloors(Integer floors) { this.floors = floors; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
