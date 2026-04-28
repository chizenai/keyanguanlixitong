package com.lab.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.common.Result;
import com.lab.entity.Permission;
import com.lab.entity.Role;
import com.lab.mapper.PermissionMapper;
import com.lab.mapper.RoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/role")
@CrossOrigin
public class RoleController {

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private PermissionMapper permissionMapper;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:role')")
    public Result<Page<Role>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String roleName) {

        Page<Role> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();

        if (roleName != null && !roleName.isEmpty()) {
            wrapper.like(Role::getRoleName, roleName);
        }

        wrapper.orderByDesc(Role::getCreateTime);
        Page<Role> result = roleMapper.selectPage(page, wrapper);
        
        return Result.success(result);
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyAuthority('system:role', 'system:user')")
    public Result<List<Role>> getAllRoles() {
        List<Role> roles = roleMapper.selectList(
                new LambdaQueryWrapper<Role>().orderByAsc(Role::getRoleCode)
        );
        return Result.success(roles);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:role')")
    public Result<Role> getById(@PathVariable Long id) {
        Role role = roleMapper.selectById(id);
        return Result.success(role);
    }

    @PostMapping
    @Transactional
    @PreAuthorize("hasAuthority('system:role')")
    public Result<String> add(@RequestBody Role role) {
        Role existingRole = roleMapper.selectOne(
                new LambdaQueryWrapper<Role>().eq(Role::getRoleCode, role.getRoleCode())
        );

        if (existingRole != null) {
            return Result.error("角色编码已存在");
        }

        role.setCreateTime(LocalDateTime.now());
        role.setUpdateTime(LocalDateTime.now());
        roleMapper.insert(role);

        return Result.success("添加成功");
    }

    @PutMapping
    @Transactional
    @PreAuthorize("hasAuthority('system:role')")
    public Result<String> update(@RequestBody Role role) {
        role.setUpdateTime(LocalDateTime.now());
        roleMapper.updateById(role);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    @Transactional
    @PreAuthorize("hasAuthority('system:role')")
    public Result<String> delete(@PathVariable Long id) {
        roleMapper.deleteRolePermissionsByRoleId(id);
        roleMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @GetMapping("/{id}/permissions")
    @PreAuthorize("hasAuthority('system:role')")
    public Result<List<Long>> getRolePermissions(@PathVariable Long id) {
        List<Long> permissionIds = roleMapper.selectPermissionIdsByRoleId(id);
        return Result.success(permissionIds);
    }

    @PutMapping("/{id}/permissions")
    @Transactional
    @PreAuthorize("hasAuthority('system:role')")
    public Result<String> updateRolePermissions(
            @PathVariable Long id,
            @RequestBody List<Long> permissionIds) {
        
        roleMapper.deleteRolePermissionsByRoleId(id);
        
        if (permissionIds != null && !permissionIds.isEmpty()) {
            for (Long permissionId : permissionIds) {
                roleMapper.insertRolePermission(id, permissionId);
            }
        }
        
        return Result.success("权限更新成功");
    }

    @GetMapping("/permissions/tree")
    @PreAuthorize("hasAuthority('system:role')")
    public Result<List<Permission>> getPermissionTree() {
        List<Permission> permissions = permissionMapper.selectList(
                new LambdaQueryWrapper<Permission>()
                        .eq(Permission::getStatus, 1)
                        .orderByAsc(Permission::getSort)
        );
        return Result.success(permissions);
    }
}
