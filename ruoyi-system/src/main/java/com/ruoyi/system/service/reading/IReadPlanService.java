package com.ruoyi.system.service.reading;

import java.util.List;
import com.ruoyi.system.domain.reading.ReadPlan;

public interface IReadPlanService
{
    public ReadPlan selectReadPlanById(Long planId);

    public List<ReadPlan> selectReadPlanList(ReadPlan plan);

    public int insertReadPlan(ReadPlan plan);

    public int updateReadPlan(ReadPlan plan);

    public int deleteReadPlanByIds(Long[] planIds);
}
