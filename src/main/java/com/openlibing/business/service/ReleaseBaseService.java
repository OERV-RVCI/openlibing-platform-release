package com.openlibing.business.service;

import com.openlibing.business.query.TemplatePageQuery;
import com.openlibing.common.domain.DataResult;

/**
 * Description: 发布基础功能
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
public interface ReleaseBaseService {

    DataResult queryReleaseGroupTree(String userId, String projectId);

    DataResult queryReleaseTemplatePage(String userId, String projectId, TemplatePageQuery query);
}
