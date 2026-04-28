package com.lab.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab.common.Result;
import com.lab.entity.*;
import com.lab.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/statistics")
@CrossOrigin
public class StatisticsController {

    @Autowired
    private ProjectMapper projectMapper;

    @Autowired
    private EquipmentMapper equipmentMapper;

    @Autowired
    private MaterialMapper materialMapper;

    @Autowired
    private MaterialLogMapper materialLogMapper;

    @Autowired
    private AnnouncementMapper announcementMapper;

    @Autowired
    private UserMapper userMapper;

    @GetMapping("/dashboard")
    @PreAuthorize("hasAuthority('statistics:dashboard')")
    public Result<Map<String, Object>> getDashboardData() {
        Map<String, Object> result = new HashMap<>();
        
        long projectCount = projectMapper.selectCount(null);
        long equipmentCount = equipmentMapper.selectCount(null);
        long materialCount = materialMapper.selectCount(null);
        
        long lowStockCount = materialMapper.selectCount(
                new LambdaQueryWrapper<Material>()
                        .apply("stock_quantity <= min_stock")
        );
        
        result.put("projectCount", projectCount);
        result.put("equipmentCount", equipmentCount);
        result.put("materialCount", materialCount);
        result.put("lowStockCount", lowStockCount);
        
        return Result.success(result);
    }

    @GetMapping("/project/status")
    @PreAuthorize("hasAuthority('statistics:lab')")
    public Result<Map<String, Object>> getProjectStatusStatistics() {
        Map<String, Object> result = new HashMap<>();
        
        long ongoingCount = projectMapper.selectCount(
                new LambdaQueryWrapper<Project>().eq(Project::getStatus, "ongoing")
        );
        long completedCount = projectMapper.selectCount(
                new LambdaQueryWrapper<Project>().eq(Project::getStatus, "completed")
        );
        long planningCount = projectMapper.selectCount(
                new LambdaQueryWrapper<Project>().eq(Project::getStatus, "planning")
        );
        long suspendedCount = projectMapper.selectCount(
                new LambdaQueryWrapper<Project>().eq(Project::getStatus, "suspended")
        );
        
        result.put("ongoing", ongoingCount);
        result.put("completed", completedCount);
        result.put("planning", planningCount);
        result.put("suspended", suspendedCount);
        
        return Result.success(result);
    }

    @GetMapping("/equipment/status")
    @PreAuthorize("hasAuthority('statistics:lab')")
    public Result<Map<String, Object>> getEquipmentStatusStatistics() {
        Map<String, Object> result = new HashMap<>();
        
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
        
        result.put("available", availableCount);
        result.put("inUse", inUseCount);
        result.put("maintenance", maintenanceCount);
        result.put("scrapped", scrappedCount);
        
        return Result.success(result);
    }

    @GetMapping("/material/type")
    @PreAuthorize("hasAuthority('statistics:material')")
    public Result<List<Map<String, Object>>> getMaterialTypeStatistics() {
        List<Material> materials = materialMapper.selectList(null);
        Map<String, Integer> typeCount = new LinkedHashMap<>();
        
        for (Material material : materials) {
            String type = material.getMaterialType();
            if (type == null || type.isEmpty()) {
                type = "其他";
            }
            typeCount.put(type, typeCount.getOrDefault(type, 0) + 1);
        }
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : typeCount.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", entry.getKey());
            item.put("value", entry.getValue());
            result.add(item);
        }
        
        return Result.success(result);
    }

    @GetMapping("/material/stock")
    @PreAuthorize("hasAuthority('statistics:material')")
    public Result<List<Map<String, Object>>> getMaterialStockStatistics() {
        List<Material> materials = materialMapper.selectList(
                new LambdaQueryWrapper<Material>()
                        .orderByDesc(Material::getStockQuantity)
                        .last("LIMIT 10")
        );
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (Material material : materials) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", material.getMaterialName());
            item.put("stock", material.getStockQuantity());
            item.put("minStock", material.getMinStock());
            item.put("isLowStock", material.getStockQuantity() <= material.getMinStock());
            result.add(item);
        }
        
        return Result.success(result);
    }

    @GetMapping("/material/low-stock")
    @PreAuthorize("hasAuthority('statistics:material')")
    public Result<List<Material>> getLowStockMaterials() {
        List<Material> materials = materialMapper.selectList(
                new LambdaQueryWrapper<Material>()
                        .apply("stock_quantity <= min_stock")
                        .orderByAsc(Material::getStockQuantity)
        );
        return Result.success(materials);
    }

    @GetMapping("/lab/overview")
    @PreAuthorize("hasAuthority('statistics:lab')")
    public Result<Map<String, Object>> getLabOverview() {
        Map<String, Object> result = new HashMap<>();
        
        long totalProjects = projectMapper.selectCount(null);
        long ongoingProjects = projectMapper.selectCount(
                new LambdaQueryWrapper<Project>().eq(Project::getStatus, "ongoing")
        );
        long completedProjects = projectMapper.selectCount(
                new LambdaQueryWrapper<Project>().eq(Project::getStatus, "completed")
        );
        
        long totalEquipment = equipmentMapper.selectCount(null);
        long availableEquipment = equipmentMapper.selectCount(
                new LambdaQueryWrapper<Equipment>().eq(Equipment::getStatus, "available")
        );
        
        long totalMaterials = materialMapper.selectCount(null);
        long lowStockMaterials = materialMapper.selectCount(
                new LambdaQueryWrapper<Material>()
                        .apply("stock_quantity <= min_stock")
        );
        
        long totalUsers = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getStatus, 1)
        );
        
        result.put("totalProjects", totalProjects);
        result.put("ongoingProjects", ongoingProjects);
        result.put("completedProjects", completedProjects);
        result.put("totalEquipment", totalEquipment);
        result.put("availableEquipment", availableEquipment);
        result.put("totalMaterials", totalMaterials);
        result.put("lowStockMaterials", lowStockMaterials);
        result.put("totalUsers", totalUsers);
        
        return Result.success(result);
    }

    @GetMapping("/announcements/latest")
    public Result<List<Announcement>> getLatestAnnouncements(
            @RequestParam(defaultValue = "5") Integer limit) {
        List<Announcement> announcements = announcementMapper.selectList(
                new LambdaQueryWrapper<Announcement>()
                        .eq(Announcement::getStatus, "published")
                        .orderByDesc(Announcement::getPublishTime)
                        .last("LIMIT " + limit)
        );
        return Result.success(announcements);
    }
}
