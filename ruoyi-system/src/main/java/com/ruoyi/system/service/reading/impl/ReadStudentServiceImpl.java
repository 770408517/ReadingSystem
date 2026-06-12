package com.ruoyi.system.service.reading.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.system.domain.reading.ReadStudent;
import com.ruoyi.system.mapper.reading.ReadStudentMapper;
import com.ruoyi.system.service.reading.IReadStudentService;

@Service
public class ReadStudentServiceImpl implements IReadStudentService
{
    @Autowired
    private ReadStudentMapper studentMapper;

    @Override
    public ReadStudent selectReadStudentById(Long studentId)
    {
        return studentMapper.selectReadStudentById(studentId);
    }

    @Override
    public List<ReadStudent> selectReadStudentList(ReadStudent student)
    {
        return studentMapper.selectReadStudentList(student);
    }

    @Override
    public int insertReadStudent(ReadStudent student)
    {
        student.setCreateTime(DateUtils.getNowDate());
        return studentMapper.insertReadStudent(student);
    }

    @Override
    public int updateReadStudent(ReadStudent student)
    {
        student.setUpdateTime(DateUtils.getNowDate());
        return studentMapper.updateReadStudent(student);
    }

    @Override
    public int deleteReadStudentByIds(Long[] studentIds)
    {
        return studentMapper.deleteReadStudentByIds(studentIds);
    }
}
