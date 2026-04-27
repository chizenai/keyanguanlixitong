package com.lab.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.common.Result;
import com.lab.entity.Project;
import com.lab.mapper.ProjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/project")
@CrossOrigin
public class ProjectController {

    @Autowired
    private ProjectMapper projectMapper;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('project:list')")
    public Result<Page<Project>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String projectName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String projectType) {

        Page<Project> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();

        if (projectName != null && !projectName.isEmpty()) {
            wrapper.like(Project::getProjectName, projectName);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Project::getStatus, status);
        }
        if (projectType != null && !projectType.isEmpty()) {
            wrapper.eq(Project::getProjectType, projectType);
        }

        wrapper.orderByDesc(Project::getCreateTime);
        Page<Project> result = projectMapper.selectPage(page, wrapper);
        
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('project:list')")
    public Result<Project> getById(@PathVariable Long id) {
        Project project = projectMapper.selectById(id);
        return Result.success(project);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('project:list')")
    public Result<String> add(@RequestBody Project project) {
        project.setStatus("planning");
        project.setProgress(0);
        projectMapper.insert(project);
        return Result.success("添加成功");
    }

    @PutMapping
    @PreAuthorize("hasAuthority('project:list')")
    public Result<String> update(@RequestBody Project project) {
        projectMapper.updateById(project);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('project:list')")
    public Result<String> delete(@PathVariable Long id) {
        projectMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @PutMapping("/{id}/progress")
    @PreAuthorize("hasAuthority('project:progress')")
    public Result<String> updateProgress(@PathVariable Long id, @RequestParam Integer progress) {
        Project project = new Project();
        project.setId(id);
        project.setProgress(progress);
        
        if (progress >= 100) {
            project.setStatus("completed");
        }
        
        projectMapper.updateById(project);
        return Result.success("进度更新成功");
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAuthority('project:list')")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam String status) {
        Project project = new Project();
        project.setId(id);
        project.setStatus(status);
        projectMapper.updateById(project);
        return Result.success("状态更新成功");
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasAuthority('statistics:dashboard')")
    public Result<List<Project>> getStatistics() {
        List<Project> projects = projectMapper.selectList(null);
        return Result.success(projects);
    }
}