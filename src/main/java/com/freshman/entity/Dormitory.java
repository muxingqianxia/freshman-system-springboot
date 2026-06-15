package com.freshman.entity;

import com.baomidou.mybatisplus.annotation.*;

@TableName("dormitories")
public class Dormitory {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer buildingId;
    private String roomNumber;
    private Integer capacity;
    private String description;
    @TableField(exist = false)
    private Building building;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getBuildingId() { return buildingId; }
    public void setBuildingId(Integer buildingId) { this.buildingId = buildingId; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Building getBuilding() { return building; }
    public void setBuilding(Building building) { this.building = building; }
}
