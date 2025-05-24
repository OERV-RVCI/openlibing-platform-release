package com.openlibing.platformrelease.business.query;

import com.openlibing.platformrelease.common.page.BasePageReqVO;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 仓库分页查询参数
 */
@Data
public class ReleaseFieldItemsPageQuery extends BasePageReqVO {

    // 评审领域ID
    @NotNull(message = "评审领域ID不能为空")
    private Integer fieldId;
    // 评审项内容
    private String itemContent;

}
