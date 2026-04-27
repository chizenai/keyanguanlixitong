package com.lab.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("equipment")
public class Equipment {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String equipmentName;
    
    private String equipmentCode;
    
    private String equipmentType;
    
    private String model;
    
    private String specification;
    
    private String manufacturer;
    
    private LocalDate purchaseDate;
    
    private BigDecimal purchasePrice;
    
    private String location;
    
    private String status;
    
    private String description;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}