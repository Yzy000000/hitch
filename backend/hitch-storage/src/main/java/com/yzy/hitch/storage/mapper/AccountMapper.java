package com.yzy.hitch.storage.mapper;


import com.yzy.hitch.modules.po.AccountPO;

import java.util.List;

public interface AccountMapper {
    int deleteByPrimaryKey(String id);

    int insert(AccountPO record);

    int insertSelective(AccountPO record);

    AccountPO selectByPrimaryKey(String id);


    int updateByPrimaryKeySelective(AccountPO record);

    int updateByPrimaryKey(AccountPO record);

    AccountPO checkLogin(AccountPO accountPO);
}