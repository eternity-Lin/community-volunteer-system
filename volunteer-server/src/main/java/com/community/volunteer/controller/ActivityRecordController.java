package com.community.volunteer.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.volunteer.common.LoginInterceptor;
import com.community.volunteer.common.Result;
import com.community.volunteer.entity.Activity;
import com.community.volunteer.entity.ActivityRecord;
import com.community.volunteer.entity.User;
import com.community.volunteer.service.ActivityRecordService;
import com.community.volunteer.service.ActivityService;
import com.community.volunteer.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/record")
public class ActivityRecordController {

    @Autowired
    private ActivityRecordService activityRecordService;

    @Autowired
    private ActivityService activityService;

    @Autowired
    private UserService userService;

    @GetMapping("/my")
    public Result<Page<Map<String, Object>>> myRecords(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        User user = (User) request.getSession().getAttribute(LoginInterceptor.USER_KEY);
        LambdaQueryWrapper<ActivityRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityRecord::getUserId, user.getId());
        wrapper.eq(ActivityRecord::getDeleted, 0);
        wrapper.orderByDesc(ActivityRecord::getCreateTime);
        Page<ActivityRecord> recordPage = activityRecordService.page(new Page<>(page, size), wrapper);

        List<Long> activityIds = recordPage.getRecords().stream()
                .map(ActivityRecord::getActivityId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, Activity> activityMap = activityService.listByIds(activityIds).stream()
                .collect(Collectors.toMap(Activity::getId, a -> a));

        List<Map<String, Object>> list = recordPage.getRecords().stream().map(r -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", r.getId());
            map.put("status", r.getStatus());
            map.put("createTime", r.getCreateTime());
            Activity activity = activityMap.get(r.getActivityId());
            if (activity != null) {
                map.put("activityTitle", activity.getTitle());
                map.put("activityLocation", activity.getLocation());
                map.put("activityStartTime", activity.getStartTime());
                map.put("activityEndTime", activity.getEndTime());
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
            @RequestParam(required = false) Long activityId) {
        LambdaQueryWrapper<ActivityRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityRecord::getDeleted, 0);
        wrapper.ne(ActivityRecord::getStatus, 2);
        if (activityId != null) {
            wrapper.eq(ActivityRecord::getActivityId, activityId);
        }
        wrapper.orderByDesc(ActivityRecord::getCreateTime);
        Page<ActivityRecord> recordPage = activityRecordService.page(new Page<>(page, size), wrapper);

        List<Long> userIds = recordPage.getRecords().stream()
                .map(ActivityRecord::getUserId)
                .distinct()
                .collect(Collectors.toList());
        List<Long> activityIds = recordPage.getRecords().stream()
                .map(ActivityRecord::getActivityId)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, User> userMap = userService.listByIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));
        Map<Long, Activity> activityMap = activityService.listByIds(activityIds).stream()
                .collect(Collectors.toMap(Activity::getId, a -> a));

        List<Map<String, Object>> list = recordPage.getRecords().stream().map(r -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", r.getId());
            map.put("status", r.getStatus());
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
}
