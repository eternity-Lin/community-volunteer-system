package com.community.volunteer.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.community.volunteer.entity.ActivityRecord;
import com.community.volunteer.mapper.ActivityRecordMapper;
import com.community.volunteer.service.ActivityRecordService;
import org.springframework.stereotype.Service;

@Service
public class ActivityRecordServiceImpl extends ServiceImpl<ActivityRecordMapper, ActivityRecord> implements ActivityRecordService {
}
