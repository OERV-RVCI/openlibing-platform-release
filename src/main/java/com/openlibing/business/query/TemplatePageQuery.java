package com.openlibing.business.query;

import com.openlibing.common.page.BasePageReqVO;
import lombok.Data;

/**
 * 模板分页查询参数
 */
@Data
public class TemplatePageQuery extends BasePageReqVO {

    // 模板名称
    private String templateName;
}
