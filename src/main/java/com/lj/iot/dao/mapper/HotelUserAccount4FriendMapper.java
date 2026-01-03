package com.lj.iot.dao.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.github.yulichang.base.MPJBaseMapper;
import com.lj.iot.dao.entity.HotelUserAccount;
import org.apache.ibatis.annotations.Mapper;


@Mapper
@DS("4friend")
public interface HotelUserAccount4FriendMapper extends MPJBaseMapper<HotelUserAccount> {

}