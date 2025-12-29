package com.ruoyi.common.core.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageResult<T> {
    private List<T> records;        // 数据列表
    private Long total;             // 总条数
    private Integer pageNum;        // 当前页
    private Integer pageSize;       // 页大小
}
