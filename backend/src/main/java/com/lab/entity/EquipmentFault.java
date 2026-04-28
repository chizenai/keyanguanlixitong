package com.lab.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("equipment_fault")
public class EquipmentFault {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long equipmentId;
    
    private Long reporterId;
    
    private String faultDescription;
    
    private LocalDateTime reportTime;
    
    private String status;
    
    private Long handlerId;
    
    private LocalDateTime handleTime;
    
    private String handleResult;
    
    private BigDecimal cost;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    @TableField(exist = false)
    private String equipmentName;
    
    @TableField(exist = false)
    private String reporterName;
    
    @TableField(exist = false)
    private String handlerName;
}
