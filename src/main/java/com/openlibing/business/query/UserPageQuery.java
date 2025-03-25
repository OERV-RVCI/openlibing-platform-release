package com.openlibing.business.query;

import com.openlibing.common.page.BasePageReqVO;
import lombok.Data;

/**
 * 仓库分页查询参数
 */
@Data
public class UserPageQuery extends BasePageReqVO {

    // 用户名称
    private String userName;

}
