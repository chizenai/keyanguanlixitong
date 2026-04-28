package com.lab.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.common.Result;
import com.lab.entity.Announcement;
import com.lab.entity.User;
import com.lab.mapper.AnnouncementMapper;
import com.lab.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/announcement")
@CrossOrigin
public class AnnouncementController {

    @Autowired
    private AnnouncementMapper announcementMapper;

    @Autowired
    private UserMapper userMapper;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('announcement:list')")
    public Result<Page<Announcement>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String status) {

        Page<Announcement> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();

        if (title != null && !title.isEmpty()) {
            wrapper.like(Announcement::getTitle, title);
        }
        if (priority != null && !priority.isEmpty()) {
            wrapper.eq(Announcement::getPriority, priority);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Announcement::getStatus, status);
        }

        wrapper.orderByDesc(Announcement::getCreateTime);
        Page<Announcement> result = announcementMapper.selectPage(page, wrapper);
        
        for (Announcement announcement : result.getRecords()) {
            if (announcement.getAuthorId() != null) {
                User author = userMapper.selectById(announcement.getAuthorId());
                if (author != null) {
                    announcement.setAuthorName(author.getRealName());
                }
            }
        }
        
        return Result.success(result);
    }

    @GetMapping("/latest")
    public Result<List<Announcement>> getLatestAnnouncements(
            @RequestParam(defaultValue = "5") Integer limit) {
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Announcement::getStatus, "published")
                .orderByDesc(Announcement::getPublishTime)
                .last("LIMIT " + limit);
        
        List<Announcement> announcements = announcementMapper.selectList(wrapper);
        
        for (Announcement announcement : announcements) {
            if (announcement.getAuthorId() != null) {
                User author = userMapper.selectById(announcement.getAuthorId());
                if (author != null) {
                    announcement.setAuthorName(author.getRealName());
                }
            }
        }
        
        return Result.success(announcements);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('announcement:list')")
    public Result<Announcement> getById(@PathVariable Long id) {
        Announcement announcement = announcementMapper.selectById(id);
        
        if (announcement != null) {
            if (announcement.getViewCount() == null) {
                announcement.setViewCount(0);
            }
            announcement.setViewCount(announcement.getViewCount() + 1);
            announcementMapper.updateById(announcement);
            
            if (announcement.getAuthorId() != null) {
                User author = userMapper.selectById(announcement.getAuthorId());
                if (author != null) {
                    announcement.setAuthorName(author.getRealName());
                }
            }
        }
        
        return Result.success(announcement);
    }

    @PostMapping
    @Transactional
    @PreAuthorize("hasAuthority('announcement:list')")
    public Result<String> add(@RequestBody Announcement announcement, Authentication authentication) {
        String username = authentication.getName();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        
        if (user != null) {
            announcement.setAuthorId(user.getId());
        }
        
        announcement.setPublishTime(LocalDateTime.now());
        announcement.setStatus("published");
        announcement.setViewCount(0);
        announcement.setCreateTime(LocalDateTime.now());
        announcement.setUpdateTime(LocalDateTime.now());
        
        announcementMapper.insert(announcement);
        
        return Result.success("发布成功");
    }

    @PutMapping
    @Transactional
    @PreAuthorize("hasAuthority('announcement:list')")
    public Result<String> update(@RequestBody Announcement announcement) {
        announcement.setUpdateTime(LocalDateTime.now());
        announcementMapper.updateById(announcement);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    @Transactional
    @PreAuthorize("hasAuthority('announcement:list')")
    public Result<String> delete(@PathVariable Long id) {
        announcementMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
