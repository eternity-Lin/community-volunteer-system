package com.community.volunteer.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.volunteer.common.LoginInterceptor;
import com.community.volunteer.common.Result;
import com.community.volunteer.dto.ActivityDTO;
import com.community.volunteer.entity.Activity;
import com.community.volunteer.entity.ActivityRecord;
import com.community.volunteer.entity.User;
import com.community.volunteer.service.ActivityRecordService;
import com.community.volunteer.service.ActivityService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/activity")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @Autowired
    private ActivityRecordService activityRecordService;

    @GetMapping("/list")
    public Result<Page<Activity>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Activity::getDeleted, 0);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Activity::getTitle, keyword);
        }
        if (status != null) {
            wrapper.eq(Activity::getStatus, status);
        }
        wrapper.orderByDesc(Activity::getCreateTime);
        Page<Activity> result = activityService.page(new Page<>(page, size), wrapper);
        return Result.success(result);
    }

    @GetMapping("/available")
    public Result<List<Activity>> available() {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Activity::getDeleted, 0);
        wrapper.in(Activity::getStatus, 0, 1);
        wrapper.orderByDesc(Activity::getStartTime);
        List<Activity> list = activityService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Activity> getById(@PathVariable Long id) {
        Activity activity = activityService.getById(id);
        return Result.success(activity);
    }

    @PostMapping
    public Result<String> save(@RequestBody ActivityDTO activityDTO) {
        Activity activity = new Activity();
        BeanUtils.copyProperties(activityDTO, activity);
        activity.setJoinedNum(0);
        activity.setStatus(0);
        activityService.save(activity);
        return Result.success("创建成功");
    }

    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody ActivityDTO activityDTO) {
        Activity activity = new Activity();
        BeanUtils.copyProperties(activityDTO, activity);
        activity.setId(id);
        activityService.updateById(activity);
        return Result.success("更新成功");
    }

    @PutMapping("/{id}/status")
    public Result<String> updateStatus(@PathVariable Long id, @RequestBody java.util.Map<String, Integer> params) {
        Integer status = params.get("status");
        Activity activity = new Activity();
        activity.setId(id);
        activity.setStatus(status);
        activityService.updateById(activity);
        return Result.success("操作成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        activityService.removeById(id);
        return Result.success("删除成功");
    }

    @PostMapping("/{id}/join")
    public Result<String> join(@PathVariable Long id, HttpServletRequest request) {
        User user = (User) request.getSession().getAttribute(LoginInterceptor.USER_KEY);
        Activity activity = activityService.getById(id);
        if (activity == null || activity.getDeleted() == 1) {
            return Result.error("活动不存在");
        }
        if (activity.getStatus() == 2) {
            return Result.error("活动已结束");
        }
        if (activity.getStatus() == 3) {
            return Result.error("活动已下架");
        }
        if (activity.getJoinedNum() >= activity.getRecruitNum()) {
            return Result.error("活动已满员");
        }
        if (activity.getEndTime().isBefore(LocalDateTime.now())) {
            return Result.error("活动已结束");
        }
        long count = activityRecordService.lambdaQuery()
                .eq(ActivityRecord::getUserId, user.getId())
                .eq(ActivityRecord::getActivityId, id)
                .eq(ActivityRecord::getDeleted, 0)
                .ne(ActivityRecord::getStatus, 2)
                .count();
        if (count > 0) {
            return Result.error("已报名该活动");
        }
        ActivityRecord record = new ActivityRecord();
        record.setUserId(user.getId());
        record.setActivityId(id);
        record.setStatus(0);
        activityRecordService.save(record);

        activity.setJoinedNum(activity.getJoinedNum() + 1);
        activityService.updateById(activity);
        return Result.success("报名成功");
    }

    @PostMapping("/{id}/cancel")
    public Result<String> cancel(@PathVariable Long id, HttpServletRequest request) {
        User user = (User) request.getSession().getAttribute(LoginInterceptor.USER_KEY);
        ActivityRecord record = activityRecordService.lambdaQuery()
                .eq(ActivityRecord::getUserId, user.getId())
                .eq(ActivityRecord::getActivityId, id)
                .eq(ActivityRecord::getDeleted, 0)
                .one();
        if (record == null) {
            return Result.error("未报名该活动");
        }
        record.setStatus(2);
        activityRecordService.updateById(record);

        Activity activity = activityService.getById(id);
        if (activity != null) {
            activity.setJoinedNum(Math.max(0, activity.getJoinedNum() - 1));
            activityService.updateById(activity);
        }
        return Result.success("取消报名成功");
    }

    @GetMapping("/{id}/joined")
    public Result<Boolean> joined(@PathVariable Long id, HttpServletRequest request) {
        User user = (User) request.getSession().getAttribute(LoginInterceptor.USER_KEY);
        long count = activityRecordService.lambdaQuery()
                .eq(ActivityRecord::getUserId, user.getId())
                .eq(ActivityRecord::getActivityId, id)
                .eq(ActivityRecord::getDeleted, 0)
                .ne(ActivityRecord::getStatus, 2)
                .count();
        return Result.success(count > 0);
    }
}
