package com.lab.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("material")
public class Material {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String materialName;
    
    private String materialCode;
    
    private String materialType;
    
    private String specification;
    
    private String unit;
    
    private Integer stockQuantity;
    
    private Integer minStock;
    
    private Integer maxStock;
    
    private Integer isHazardous;
    
    private String hazardousLevel;
    
    private String storageCondition;
    
    private String description;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}