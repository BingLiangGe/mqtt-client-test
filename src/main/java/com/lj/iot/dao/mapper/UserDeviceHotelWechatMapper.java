package com.lj.iot.dao.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.github.yulichang.base.MPJBaseMapper;
import com.lj.iot.dao.entity.UserDevice;
import org.apache.ibatis.annotations.Mapper;

@Mapper
@DS("hotelAppAndWechat")
public interface UserDeviceHotelWechatMapper extends MPJBaseMapper<UserDevice> {

}
