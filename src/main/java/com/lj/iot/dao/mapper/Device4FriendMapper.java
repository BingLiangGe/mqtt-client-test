package com.lj.iot.dao.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.github.yulichang.base.MPJBaseMapper;
import com.lj.iot.dao.entity.Device;
import org.apache.ibatis.annotations.Mapper;

@Mapper
@DS("4friend")
public interface Device4FriendMapper extends MPJBaseMapper<Device> {

}
