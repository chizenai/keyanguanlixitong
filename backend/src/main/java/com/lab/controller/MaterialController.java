package com.lab.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.common.Result;
import com.lab.entity.Material;
import com.lab.entity.MaterialLog;
import com.lab.mapper.MaterialLogMapper;
import com.lab.mapper.MaterialMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/material")
@CrossOrigin
public class MaterialController {

    @Autowired
    private MaterialMapper materialMapper;

    @Autowired
    private MaterialLogMapper materialLogMapper;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('material:list')")
    public Result<Page<Material>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String materialName,
            @RequestParam(required = false) Integer isHazardous,
            @RequestParam(required = false) String materialType) {

        Page<Material> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<>();

        if (materialName != null && !materialName.isEmpty()) {
            wrapper.like(Material::getMaterialName, materialName);
        }
        if (isHazardous != null) {
            wrapper.eq(Material::getIsHazardous, isHazardous);
        }
        if (materialType != null && !materialType.isEmpty()) {
            wrapper.eq(Material::getMaterialType, materialType);
        }

        wrapper.orderByDesc(Material::getCreateTime);
        Page<Material> result = materialMapper.selectPage(page, wrapper);
        
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('material:list')")
    public Result<Material> getById(@PathVariable Long id) {
        Material material = materialMapper.selectById(id);
        return Result.success(material);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('material:list')")
    public Result<String> add(@RequestBody Material material) {
        material.setStockQuantity(0);
        materialMapper.insert(material);
        return Result.success("添加成功");
    }

    @PutMapping
    @PreAuthorize("hasAuthority('material:list')")
    public Result<String> update(@RequestBody Material material) {
        materialMapper.updateById(material);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('material:list')")
    public Result<String> delete(@PathVariable Long id) {
        materialMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @PostMapping("/stock/in")
    @Transactional
    @PreAuthorize("hasAuthority('material:log')")
    public Result<String> stockIn(@RequestBody MaterialLog log, Authentication authentication) {
        Material material = materialMapper.selectById(log.getMaterialId());
        if (material == null) {
            return Result.error("材料不存在");
        }

        int beforeQuantity = material.getStockQuantity();
        int afterQuantity = beforeQuantity + log.getQuantity();

        material.setStockQuantity(afterQuantity);
        materialMapper.updateById(material);

        log.setOperationType("in");
        log.setBeforeQuantity(beforeQuantity);
        log.setAfterQuantity(afterQuantity);
        log.setOperationTime(LocalDateTime.now());
        materialLogMapper.insert(log);

        return Result.success("入库成功");
    }

    @PostMapping("/stock/out")
    @Transactional
    @PreAuthorize("hasAuthority('material:log')")
    public Result<String> stockOut(@RequestBody MaterialLog log, Authentication authentication) {
        Material material = materialMapper.selectById(log.getMaterialId());
        if (material == null) {
            return Result.error("材料不存在");
        }

        int beforeQuantity = material.getStockQuantity();
        if (beforeQuantity < log.getQuantity()) {
            return Result.error("库存不足");
        }

        int afterQuantity = beforeQuantity - log.getQuantity();

        material.setStockQuantity(afterQuantity);
        materialMapper.updateById(material);

        log.setOperationType("out");
        log.setBeforeQuantity(beforeQuantity);
        log.setAfterQuantity(afterQuantity);
        log.setOperationTime(LocalDateTime.now());
        materialLogMapper.insert(log);

        if (afterQuantity <= material.getMinStock()) {
            System.out.println("库存预警：材料 " + material.getMaterialName() + " 库存不足");
        }

        if (material.getIsHazardous() == 1) {
            System.out.println("危化品出库预警：材料 " + material.getMaterialName());
        }

        return Result.success("出库成功");
    }

    @GetMapping("/log/list")
    @PreAuthorize("hasAuthority('material:log')")
    public Result<Page<MaterialLog>> logList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long materialId,
            @RequestParam(required = false) String operationType) {

        Page<MaterialLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<MaterialLog> wrapper = new LambdaQueryWrapper<>();

        if (materialId != null) {
            wrapper.eq(MaterialLog::getMaterialId, materialId);
        }
        if (operationType != null && !operationType.isEmpty()) {
            wrapper.eq(MaterialLog::getOperationType, operationType);
        }

        wrapper.orderByDesc(MaterialLog::getOperationTime);
        Page<MaterialLog> result = materialLogMapper.selectPage(page, wrapper);
        
        return Result.success(result);
    }

    @GetMapping("/low-stock")
    @PreAuthorize("hasAuthority('material:alert')")
    public Result<List<Material>> getLowStockMaterials() {
        List<Material> materials = materialMapper.selectList(
                new LambdaQueryWrapper<Material>()
                        .apply("stock_quantity <= min_stock")
                        .orderByAsc(Material::getStockQuantity)
        );
        return Result.success(materials);
    }

    @GetMapping("/hazardous")
    @PreAuthorize("hasAuthority('material:list')")
    public Result<List<Material>> getHazardousMaterials() {
        List<Material> materials = materialMapper.selectList(
                new LambdaQueryWrapper<Material>()
                        .eq(Material::getIsHazardous, 1)
                        .orderByAsc(Material::getMaterialName)
        );
        return Result.success(materials);
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasAuthority('statistics:material')")
    public Result<List<Material>> getStatistics() {
        List<Material> materials = materialMapper.selectList(null);
        return Result.success(materials);
    }
}