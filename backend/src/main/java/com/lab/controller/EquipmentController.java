package com.lab.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.common.Result;
import com.lab.entity.Equipment;
import com.lab.entity.EquipmentBooking;
import com.lab.entity.EquipmentFault;
import com.lab.entity.User;
import com.lab.mapper.EquipmentBookingMapper;
import com.lab.mapper.EquipmentFaultMapper;
import com.lab.mapper.EquipmentMapper;
import com.lab.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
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

    @Autowired
    private EquipmentFaultMapper equipmentFaultMapper;

    @Autowired
    private UserMapper userMapper;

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

    @GetMapping("/fault/list")
    @PreAuthorize("hasAuthority('equipment:repair')")
    public Result<Page<EquipmentFault>> faultList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status) {

        Page<EquipmentFault> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<EquipmentFault> wrapper = new LambdaQueryWrapper<>();

        if (status != null && !status.isEmpty()) {
            wrapper.eq(EquipmentFault::getStatus, status);
        }

        wrapper.orderByDesc(EquipmentFault::getCreateTime);
        Page<EquipmentFault> result = equipmentFaultMapper.selectPage(page, wrapper);
        
        for (EquipmentFault fault : result.getRecords()) {
            if (fault.getEquipmentId() != null) {
                Equipment equipment = equipmentMapper.selectById(fault.getEquipmentId());
                if (equipment != null) {
                    fault.setEquipmentName(equipment.getEquipmentName());
                }
            }
            if (fault.getReporterId() != null) {
                User reporter = userMapper.selectById(fault.getReporterId());
                if (reporter != null) {
                    fault.setReporterName(reporter.getRealName());
                }
            }
            if (fault.getHandlerId() != null) {
                User handler = userMapper.selectById(fault.getHandlerId());
                if (handler != null) {
                    fault.setHandlerName(handler.getRealName());
                }
            }
        }
        
        return Result.success(result);
    }

    @GetMapping("/fault/{id}")
    @PreAuthorize("hasAuthority('equipment:repair')")
    public Result<EquipmentFault> getFaultById(@PathVariable Long id) {
        EquipmentFault fault = equipmentFaultMapper.selectById(id);
        
        if (fault != null) {
            if (fault.getEquipmentId() != null) {
                Equipment equipment = equipmentMapper.selectById(fault.getEquipmentId());
                if (equipment != null) {
                    fault.setEquipmentName(equipment.getEquipmentName());
                }
            }
            if (fault.getReporterId() != null) {
                User reporter = userMapper.selectById(fault.getReporterId());
                if (reporter != null) {
                    fault.setReporterName(reporter.getRealName());
                }
            }
        }
        
        return Result.success(fault);
    }

    @PostMapping("/fault")
    @Transactional
    @PreAuthorize("hasAuthority('equipment:repair')")
    public Result<String> reportFault(@RequestBody EquipmentFault fault, Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        
        if (user != null) {
            fault.setReporterId(user.getId());
        }
        
        fault.setStatus("pending");
        fault.setReportTime(LocalDateTime.now());
        fault.setCreateTime(LocalDateTime.now());
        fault.setUpdateTime(LocalDateTime.now());
        
        equipmentFaultMapper.insert(fault);
        
        Equipment equipment = new Equipment();
        equipment.setId(fault.getEquipmentId());
        equipment.setStatus("maintenance");
        equipmentMapper.updateById(equipment);
        
        return Result.success("报修成功");
    }

    @PutMapping("/fault/{id}/process")
    @Transactional
    @PreAuthorize("hasAuthority('equipment:repair')")
    public Result<String> processFault(
            @PathVariable Long id,
            @RequestBody EquipmentFault faultUpdate,
            Authentication authentication) {
        
        EquipmentFault fault = equipmentFaultMapper.selectById(id);
        if (fault == null) {
            return Result.error("报修记录不存在");
        }
        
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        
        if (user != null) {
            fault.setHandlerId(user.getId());
        }
        
        fault.setStatus(faultUpdate.getStatus());
        fault.setHandleResult(faultUpdate.getHandleResult());
        fault.setCost(faultUpdate.getCost());
        fault.setHandleTime(LocalDateTime.now());
        fault.setUpdateTime(LocalDateTime.now());
        
        equipmentFaultMapper.updateById(fault);
        
        if ("repaired".equals(fault.getStatus())) {
            Equipment equipment = new Equipment();
            equipment.setId(fault.getEquipmentId());
            equipment.setStatus("available");
            equipmentMapper.updateById(equipment);
        }
        
        return Result.success("处理成功");
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasAuthority('statistics:lab')")
    public Result<java.util.Map<String, Object>> getEquipmentStatistics() {
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        
        long totalCount = equipmentMapper.selectCount(null);
        
        long availableCount = equipmentMapper.selectCount(
                new LambdaQueryWrapper<Equipment>().eq(Equipment::getStatus, "available")
        );
        
        long inUseCount = equipmentMapper.selectCount(
                new LambdaQueryWrapper<Equipment>().eq(Equipment::getStatus, "in_use")
        );
        
        long maintenanceCount = equipmentMapper.selectCount(
                new LambdaQueryWrapper<Equipment>().eq(Equipment::getStatus, "maintenance")
        );
        
        long scrappedCount = equipmentMapper.selectCount(
                new LambdaQueryWrapper<Equipment>().eq(Equipment::getStatus, "scrapped")
        );
        
        result.put("totalCount", totalCount);
        result.put("availableCount", availableCount);
        result.put("inUseCount", inUseCount);
        result.put("maintenanceCount", maintenanceCount);
        result.put("scrappedCount", scrappedCount);
        
        return Result.success(result);
    }
}