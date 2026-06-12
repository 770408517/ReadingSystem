package com.ruoyi.system.service.reading;

import java.util.List;
import com.ruoyi.system.domain.reading.ReadPlanTask;

public interface IReadPlanTaskService
{
    public ReadPlanTask selectReadPlanTaskById(Long taskId);

    public List<ReadPlanTask> selectReadPlanTaskList(ReadPlanTask task);

    public int insertReadPlanTask(ReadPlanTask task);

    public int updateReadPlanTask(ReadPlanTask task);

    public int deleteReadPlanTaskByIds(Long[] taskIds);
}
