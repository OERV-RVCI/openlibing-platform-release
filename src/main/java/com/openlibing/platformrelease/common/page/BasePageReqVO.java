package com.openlibing.platformrelease.common.page;

import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Collections;

/**
 * BasePageRequestVO
 * 基础分页入参
 *
 * @author lzl
 * @date 2012/07/09 11:33
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BasePageReqVO implements Serializable {

    private static final Integer DEFAULT_PAGE = 1;
    private static final Integer DEFAULT_PAGE_SIZE = 20;
    private static final Integer DEFAULT_PAGE_SIZE_MAX = 100;

    // 页码
    @NotNull(message = "页码不能为空")
    @Min(value = 1, message = "页码最小值为1")
    @Max(value = 1000000, message = "页码最大值为1000000")
    private Integer pageNum;
    // 分页大小
    @NotNull(message = "分页大小不能为空")
    @Min(value = 1, message = "分页大小最小值为1")
    @Max(value = 100, message = "分页大小最大值为100")
    private Integer pageSize;

    public <T> Page<T> toPageRequest() {
        validate();
        return new Page<>(Math.max(pageNum, 1), pageSize);
    }

    public <T> Page<T> toPageRequest(String sortField) {
        Page<T> page = new Page<>();
        if (StringUtils.isNotBlank(sortField)) {
            page.setOrders(Collections.singletonList(OrderItem.desc(sortField)));
        }
        validate();
        page.setCurrent(pageNum);
        page.setSize(pageSize);
        return page;
    }

    public BasePageReqVO validate() {
        if (pageNum == null || pageNum < 0) {
            this.pageNum = DEFAULT_PAGE;
        }
        if (pageSize == null || pageSize <= 0) {
            this.pageSize = DEFAULT_PAGE_SIZE;
        } else if (pageSize > DEFAULT_PAGE_SIZE_MAX) {
            this.pageSize = DEFAULT_PAGE_SIZE_MAX;
        }
        return this;
    }
}
