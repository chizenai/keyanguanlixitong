package com.lab.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.common.Result;
import com.lab.entity.Equipment;
import com.lab.entity.EquipmentBooking;
import com.lab.mapper.EquipmentBookingMapper;
import com.lab.mapper.EquipmentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/equipment")
@CrossOrigin
public class EquipmentController {

    @Autowired
    private EquipmentMapper equipmentMapper;

    @Autowired
    private EquipmentBookingMapper equipmentBookingMapper;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('equipment:list')")
    public Result<Page<Equipment>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String equipmentName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String equipmentType) {

        Page<Equipment> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Equipment> wrapper = new LambdaQueryWrapper<>();

        if (equipmentName != null && !equipmentName.isEmpty()) {
            wrapper.like(Equipment::getEquipmentName, equipmentName);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Equipment::getStatus, status);
        }
        if (equipmentType != null && !equipmentType.isEmpty()) {
            wrapper.eq(Equipment::getEquipmentType, equipmentType);
        }

        wrapper.orderByDesc(Equipment::getCreateTime);
        Page<Equipment> result = equipmentMapper.selectPage(page, wrapper);
        
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('equipment:list')")
    public Result<Equipment> getById(@PathVariable Long id) {
        Equipment equipment = equipmentMapper.selectById(id);
        return Result.success(equipment);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('equipment:list')")
    public Result<String> add(@RequestBody Equipment equipment) {
        equipment.setStatus("available");
        equipmentMapper.insert(equipment);
        return Result.success("添加成功");
    }

    @PutMapping
    @PreAuthorize("hasAuthority('equipment:list')")
    public Result<String> update(@RequestBody Equipment equipment) {
        equipmentMapper.updateById(equipment);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('equipment:list')")
    public Result<String> delete(@PathVariable Long id) {
        equipmentMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @GetMapping("/booking/list")
    @PreAuthorize("hasAuthority('equipment:booking')")
    public Result<Page<EquipmentBooking>> bookingList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status) {

        Page<EquipmentBooking> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<EquipmentBooking> wrapper = new LambdaQueryWrapper<>();

        if (status != null && !status.isEmpty()) {
            wrapper.eq(EquipmentBooking::getStatus, status);
        }

        wrapper.orderByDesc(EquipmentBooking::getCreateTime);
        Page<EquipmentBooking> result = equipmentBookingMapper.selectPage(page, wrapper);
        
        return Result.success(result);
    }

    @PostMapping("/booking")
    @PreAuthorize("hasAuthority('equipment:booking')")
    public Result<String> bookEquipment(@RequestBody EquipmentBooking booking, Authentication authentication) {
        booking.setStatus("pending");
        booking.setCreateTime(LocalDateTime.now());
        equipmentBookingMapper.insert(booking);
        return Result.success("预约成功，等待管理员审核");
    }

    @PutMapping("/booking/{id}/approve")
    @PreAuthorize("hasAuthority('equipment:booking')")
    public Result<String> approveBooking(@PathVariable Long id, Authentication authentication) {
        EquipmentBooking booking = equipmentBookingMapper.selectById(id);
        if (booking == null) {
            return Result.error("预约不存在");
        }
        
        booking.setStatus("approved");
        booking.setApproveTime(LocalDateTime.now());
        equipmentBookingMapper.updateById(booking);
        
        Equipment equipment = new Equipment();
        equipment.setId(booking.getEquipmentId());
        equipment.setStatus("in_use");
        equipmentMapper.updateById(equipment);
        
        return Result.success("预约已批准");
    }

    @PutMapping("/booking/{id}/reject")
    @PreAuthorize("hasAuthority('equipment:booking')")
    public Result<String> rejectBooking(@PathVariable Long id, @RequestParam String reason) {
        EquipmentBooking booking = equipmentBookingMapper.selectById(id);
        if (booking == null) {
            return Result.error("预约不存在");
        }
        
        booking.setStatus("rejected");
        booking.setRejectReason(reason);
        booking.setApproveTime(LocalDateTime.now());
        equipmentBookingMapper.updateById(booking);
        
        return Result.success("预约已拒绝");
    }

    @GetMapping("/all")
    public Result<List<Equipment>> getAllAvailable() {
        List<Equipment> equipments = equipmentMapper.selectList(
                new LambdaQueryWrapper<Equipment>()
                        .eq(Equipment::getStatus, "available")
                        .orderByAsc(Equipment::getEquipmentName)
        );
        return Result.success(equipments);
    }
}