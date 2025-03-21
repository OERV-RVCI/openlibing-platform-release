package com.openlibing.business.controller;


import com.openlibing.business.query.TemplatePageQuery;
import com.openlibing.business.service.ReleaseBaseService;
import com.openlibing.common.domain.DataResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * Description: 发布基础功能
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
@RestController
@RequestMapping("/base")
public class ReleaseBaseController {

    @Autowired
    private ReleaseBaseService releaseBaseService;

    /**
     * 查询发布分组树
     *
     * @param userId
     * @param projectId
     * @return
     */
    @PostMapping("/queryReleaseGroupTree")
    public DataResult queryReleaseGroupTree(@RequestParam(value = "userId") String userId,
                                            @RequestParam(value = "projectId") String projectId) {
        return releaseBaseService.queryReleaseGroupTree(userId, projectId);
    }

    /**
     * 查询发布模板分页
     *
     * @param userId
     * @param query
     * @return
     */
    @PostMapping("/queryReleaseTemplatePage")
    public DataResult queryReleaseTemplatePage(@RequestParam(value = "userId") String userId,
                                               @RequestParam(value = "projectId") String projectId,
                                               @RequestBody @Validated TemplatePageQuery query) {
        return releaseBaseService.queryReleaseTemplatePage(userId, projectId, query);
    }

}
