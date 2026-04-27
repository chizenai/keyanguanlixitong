package com.lab.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("material_log")
public class MaterialLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long materialId;
    
    private String operationType;
    
    private Integer quantity;
    
    private Integer beforeQuantity;
    
    private Integer afterQuantity;
    
    private Long operatorId;
    
    private LocalDateTime operationTime;
    
    private String purpose;
    
    private String supplier;
    
    private String batchNo;
    
    private String remark;
}