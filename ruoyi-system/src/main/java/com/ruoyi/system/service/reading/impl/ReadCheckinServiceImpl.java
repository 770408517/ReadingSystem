package com.ruoyi.system.service.reading.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.system.domain.reading.ReadCheckin;
import com.ruoyi.system.domain.reading.ReadDashboard;
import com.ruoyi.system.mapper.reading.ReadCheckinMapper;
import com.ruoyi.system.service.reading.IReadCheckinService;

@Service
public class ReadCheckinServiceImpl implements IReadCheckinService
{
    @Autowired
    private ReadCheckinMapper checkinMapper;

    @Override
    public ReadCheckin selectReadCheckinById(Long checkinId)
    {
        return checkinMapper.selectReadCheckinById(checkinId);
    }

    @Override
    public List<ReadCheckin> selectReadCheckinList(ReadCheckin checkin)
    {
        return checkinMapper.selectReadCheckinList(checkin);
    }

    @Override
    public int insertReadCheckin(ReadCheckin checkin)
    {
        checkin.setCreateTime(DateUtils.getNowDate());
        return checkinMapper.insertReadCheckin(checkin);
    }

    @Override
    public int updateReadCheckin(ReadCheckin checkin)
    {
        return checkinMapper.updateReadCheckin(checkin);
    }

    @Override
    public int deleteReadCheckinByIds(Long[] checkinIds)
    {
        return checkinMapper.deleteReadCheckinByIds(checkinIds);
    }

    @Override
    public int deleteReadCheckinById(Long checkinId)
    {
        return checkinMapper.deleteReadCheckinById(checkinId);
    }

    @Override
    public ReadDashboard selectReadDashboard()
    {
        return checkinMapper.selectReadDashboard();
    }
}
