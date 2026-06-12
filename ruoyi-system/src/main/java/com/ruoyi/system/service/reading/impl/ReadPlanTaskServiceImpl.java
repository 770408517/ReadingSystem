package com.ruoyi.system.service.reading.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.system.domain.reading.ReadPlanTask;
import com.ruoyi.system.mapper.reading.ReadPlanTaskMapper;
import com.ruoyi.system.service.reading.IReadPlanTaskService;

@Service
public class ReadPlanTaskServiceImpl implements IReadPlanTaskService
{
    @Autowired
    private ReadPlanTaskMapper taskMapper;

    @Override
    public ReadPlanTask selectReadPlanTaskById(Long taskId)
    {
        return taskMapper.selectReadPlanTaskById(taskId);
    }

    @Override
    public List<ReadPlanTask> selectReadPlanTaskList(ReadPlanTask task)
    {
        return taskMapper.selectReadPlanTaskList(task);
    }

    @Override
    public int insertReadPlanTask(ReadPlanTask task)
    {
        task.setCreateTime(DateUtils.getNowDate());
        return taskMapper.insertReadPlanTask(task);
    }

    @Override
    public int updateReadPlanTask(ReadPlanTask task)
    {
        task.setUpdateTime(DateUtils.getNowDate());
        return taskMapper.updateReadPlanTask(task);
    }

    @Override
    public int deleteReadPlanTaskByIds(Long[] taskIds)
    {
        return taskMapper.deleteReadPlanTaskByIds(taskIds);
    }
}
