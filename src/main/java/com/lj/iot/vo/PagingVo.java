package com.lj.iot.vo;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;

@Data
@NoArgsConstructor
@ApiModel(value = "分页响应结果", description = "分页响应结果")
public class PagingVo<T> implements Serializable {

    @ApiModelProperty("总数")
    private long total;

    @ApiModelProperty("分页总数")
    private long pageCount;

    @ApiModelProperty("页码,从1开始")
    private long current;

    @ApiModelProperty("分页大小,从10开始")
    private long size;

    @ApiModelProperty(value = "list", required = true)
    private List<T> list = new LinkedList<>();

    public PagingVo(long pageNum, long pageSize, long totalCount, List<T> list) {
        this.total = totalCount;
        this.pageCount = (long) Math.ceil((double) totalCount / pageSize);
        this.current = pageNum;
        this.size = pageSize;
        this.list = list;
    }

    public PagingVo(Page<T> page){
        this.total = page.getTotal();
        this.pageCount = (long) Math.ceil((double) page.getTotal() / page.getSize());
        this.current = page.getCurrent();
        this.size = page.getSize();
        this.list = page.getRecords();
    }

    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }

}
