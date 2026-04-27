package com.lab.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("equipment_booking")
public class EquipmentBooking {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long equipmentId;
    
    private Long userId;
    
    private String purpose;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    private String status;
    
    private LocalDateTime approveTime;
    
    private Long approveUserId;
    
    private String rejectReason;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}