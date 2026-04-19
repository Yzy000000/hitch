package com.yzy.hitch.storage.mapper;

import com.yzy.hitch.modules.po.StrokePO;

import java.util.List;


public interface StrokeMapper {
    int deleteByPrimaryKey(String id);

    int insert(StrokePO record);

    int insertSelective(StrokePO record);

    StrokePO selectByPrimaryKey(String id);

    List<StrokePO> selectList(StrokePO record);

    int updateByPrimaryKeySelective(StrokePO record);

    int updateByPrimaryKey(StrokePO record);
}