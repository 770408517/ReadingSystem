package com.ruoyi.system.mapper.reading;

import java.util.List;
import com.ruoyi.system.domain.reading.ReadCheckin;
import com.ruoyi.system.domain.reading.ReadDashboard;

public interface ReadCheckinMapper
{
    public ReadCheckin selectReadCheckinById(Long checkinId);

    public List<ReadCheckin> selectReadCheckinList(ReadCheckin checkin);

    public int insertReadCheckin(ReadCheckin checkin);

    public int updateReadCheckin(ReadCheckin checkin);

    public int deleteReadCheckinById(Long checkinId);

    public int deleteReadCheckinByIds(Long[] checkinIds);

    public ReadDashboard selectReadDashboard();
}
