package com.community.volunteer.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.volunteer.common.LoginInterceptor;
import com.community.volunteer.common.Result;
import com.community.volunteer.entity.Activity;
import com.community.volunteer.entity.ServiceRecord;
import com.community.volunteer.entity.User;
import com.community.volunteer.service.ActivityService;
import com.community.volunteer.service.ServiceRecordService;
import com.community.volunteer.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/service")
public class ServiceRecordController {

    @Autowired
    private ServiceRecordService serviceRecordService;

    @Autowired
    private UserService userService;

    @Autowired
    private ActivityService activityService;

    @GetMapping("/my")
    public Result<Page<Map<String, Object>>> myRecords(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        User user = (User) request.getSession().getAttribute(LoginInterceptor.USER_KEY);
        LambdaQueryWrapper<ServiceRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ServiceRecord::getUserId, user.getId());
        wrapper.eq(ServiceRecord::getDeleted, 0);
        wrapper.orderByDesc(ServiceRecord::getCreateTime);
        Page<ServiceRecord> recordPage = serviceRecordService.page(new Page<>(page, size), wrapper);

        List<Long> activityIds = recordPage.getRecords().stream()
                .map(ServiceRecord::getActivityId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, Activity> activityMap = activityService.listByIds(activityIds).stream()
                .collect(Collectors.toMap(Activity::getId, a -> a));

        List<Map<String, Object>> list = recordPage.getRecords().stream().map(r -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", r.getId());
            map.put("serviceHours", r.getServiceHours());
            map.put("status", r.getStatus());
            map.put("remark", r.getRemark());
            map.put("createTime", r.getCreateTime());
            Activity activity = activityMap.get(r.getActivityId());
            if (activity != null) {
                map.put("activityTitle", activity.getTitle());
            }
            return map;
        }).collect(Collectors.toList());

        Page<Map<String, Object>> result = new Page<>();
        result.setCurrent(recordPage.getCurrent());
        result.setSize(recordPage.getSize());
        result.setTotal(recordPage.getTotal());
        result.setRecords(list);
        return Result.success(result);
    }

    @GetMapping("/list")
    public Result<Page<Map<String, Object>>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<ServiceRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ServiceRecord::getDeleted, 0);
        if (status != null) {
            wrapper.eq(ServiceRecord::getStatus, status);
        }
        wrapper.orderByDesc(ServiceRecord::getCreateTime);
        Page<ServiceRecord> recordPage = serviceRecordService.page(new Page<>(page, size), wrapper);

        List<Long> userIds = recordPage.getRecords().stream()
                .map(ServiceRecord::getUserId)
                .distinct()
                .collect(Collectors.toList());
        List<Long> activityIds = recordPage.getRecords().stream()
                .map(ServiceRecord::getActivityId)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, User> userMap = userService.listByIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));
        Map<Long, Activity> activityMap = activityService.listByIds(activityIds).stream()
                .collect(Collectors.toMap(Activity::getId, a -> a));

        List<Map<String, Object>> list = recordPage.getRecords().stream().map(r -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", r.getId());
            map.put("serviceHours", r.getServiceHours());
            map.put("status", r.getStatus());
            map.put("remark", r.getRemark());
            map.put("createTime", r.getCreateTime());
            User user = userMap.get(r.getUserId());
            if (user != null) {
                map.put("userId", user.getId());
                map.put("username", user.getUsername());
                map.put("realName", user.getRealName());
            }
            Activity activity = activityMap.get(r.getActivityId());
            if (activity != null) {
                map.put("activityId", activity.getId());
                map.put("activityTitle", activity.getTitle());
            }
            return map;
        }).collect(Collectors.toList());

        Page<Map<String, Object>> result = new Page<>();
        result.setCurrent(recordPage.getCurrent());
        result.setSize(recordPage.getSize());
        result.setTotal(recordPage.getTotal());
        result.setRecords(list);
        return Result.success(result);
    }

    @PostMapping
    public Result<String> save(@RequestBody ServiceRecord serviceRecord) {
        serviceRecord.setStatus(0);
        serviceRecordService.save(serviceRecord);
        return Result.success("添加成功");
    }

    @PutMapping("/{id}/status")
    public Result<String> updateStatus(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Integer status = (Integer) params.get("status");
        ServiceRecord record = serviceRecordService.getById(id);
        if (record == null) {
            return Result.error("记录不存在");
        }
        record.setStatus(status);
        serviceRecordService.updateById(record);

        if (status == 1) {
            User user = userService.getById(record.getUserId());
            if (user != null) {
                user.setTotalHours(user.getTotalHours() + record.getServiceHours());
                userService.updateById(user);
            }
        }
        return Result.success("审核成功");
    }
}
