package com.lj.iot.dao.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.github.yulichang.base.MPJBaseMapper;
import com.lj.iot.dao.entity.Device;
import org.apache.ibatis.annotations.Mapper;

@Mapper
@DS("hotelAppAndWechat")
public interface DeviceHotelWechatMapper extends MPJBaseMapper<Device> {

}
