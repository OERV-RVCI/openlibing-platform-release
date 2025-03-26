package com.openlibing.business.controller;


import com.openlibing.business.dto.config.ReleaseTemplateConfigDTO;
import com.openlibing.business.query.RepoPageQuery;
import com.openlibing.business.query.UserPageQuery;
import com.openlibing.business.service.ReleaseConfigService;
import com.openlibing.common.domain.DataResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * Description: 发布配置
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
@RestController
@RequestMapping("/config")
public class ReleaseConfigController {

    @Autowired
    private ReleaseConfigService releaseConfigService;

    /**
     * 查询项目下仓库分页
     *
     * @param userId
     * @param projectId
     * @param query
     * @return
     */
    @PostMapping("/queryRepoList")
    public DataResult queryRepoList(@RequestParam(value = "userId") String userId,
                                    @RequestParam(value = "projectId") String projectId,
                                    @RequestBody @Validated RepoPageQuery query) {
        return releaseConfigService.queryRepoList(userId, projectId, query);
    }

    /**
     * 查询项目下用户分页
     *
     * @param userId
     * @param projectId
     * @param query
     * @return
     */
    @PostMapping("/queryUserList")
    public DataResult queryUserList(@RequestParam(value = "userId") String userId,
                                    @RequestParam(value = "projectId") String projectId,
                                    @RequestBody @Validated UserPageQuery query) {
        return releaseConfigService.queryUserList(userId, projectId, query);
    }

    /**
     * 配置发布模板
     *
     * @param userId
     * @param projectId
     * @param dto
     * @return
     */
    @PostMapping("/configTemplate")
    public DataResult configTemplate(@RequestParam(value = "userId") String userId,
                                     @RequestParam(value = "projectId") String projectId,
                                     @RequestBody @Validated ReleaseTemplateConfigDTO dto) {
        return releaseConfigService.configTemplate(userId, projectId, dto);
    }
}
