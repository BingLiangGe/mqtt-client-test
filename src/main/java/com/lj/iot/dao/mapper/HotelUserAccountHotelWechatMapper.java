package com.lj.iot.dao.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.github.yulichang.base.MPJBaseMapper;
import com.lj.iot.dao.entity.HotelUserAccount;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author ykl
 * @since 2024/1/27
 */
@Mapper
@DS("hotelAppAndWechat")
public interface HotelUserAccountHotelWechatMapper extends MPJBaseMapper<HotelUserAccount> {

}