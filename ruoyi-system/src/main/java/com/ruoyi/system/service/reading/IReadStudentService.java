package com.ruoyi.system.service.reading;

import java.util.List;
import com.ruoyi.system.domain.reading.ReadStudent;

public interface IReadStudentService
{
    public ReadStudent selectReadStudentById(Long studentId);

    public List<ReadStudent> selectReadStudentList(ReadStudent student);

    public int insertReadStudent(ReadStudent student);

    public int updateReadStudent(ReadStudent student);

    public int deleteReadStudentByIds(Long[] studentIds);
}
