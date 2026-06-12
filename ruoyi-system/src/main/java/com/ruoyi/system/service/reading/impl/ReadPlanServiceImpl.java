package com.ruoyi.system.service.reading.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.system.domain.reading.ReadPlan;
import com.ruoyi.system.mapper.reading.ReadPlanMapper;
import com.ruoyi.system.mapper.reading.ReadPlanTaskMapper;
import com.ruoyi.system.service.reading.IReadPlanService;

@Service
public class ReadPlanServiceImpl implements IReadPlanService
{
    @Autowired
    private ReadPlanMapper planMapper;

    @Autowired
    private ReadPlanTaskMapper taskMapper;

    @Override
    public ReadPlan selectReadPlanById(Long planId)
    {
        return planMapper.selectReadPlanById(planId);
    }

    @Override
    public List<ReadPlan> selectReadPlanList(ReadPlan plan)
    {
        return planMapper.selectReadPlanList(plan);
    }

    @Override
    public int insertReadPlan(ReadPlan plan)
    {
        plan.setCreateTime(DateUtils.getNowDate());
        return planMapper.insertReadPlan(plan);
    }

    @Override
    public int updateReadPlan(ReadPlan plan)
    {
        plan.setUpdateTime(DateUtils.getNowDate());
        return planMapper.updateReadPlan(plan);
    }

    @Override
    @Transactional
    public int deleteReadPlanByIds(Long[] planIds)
    {
        taskMapper.deleteReadPlanTaskByPlanIds(planIds);
        return planMapper.deleteReadPlanByIds(planIds);
    }
}
