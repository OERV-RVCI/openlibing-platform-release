package com.openlibing.platformrelease.business.controller;


import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.platformrelease.business.dto.base.ReleaseReviewDTO;
import com.openlibing.platformrelease.business.service.ExternalInterfaceService;
import com.openlibing.platformrelease.business.validatedGroup.CommonGroups;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Description: 外部接口
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
@RestController
@RequestMapping("/externalInterface")
public class ExternalInterfaceController {

    @Autowired
    private ExternalInterfaceService externalInterfaceService;

    /**
     * 添加发布评审单
     * @param dto
     * @return
     */
    @PostMapping("/addReleaseReview")
    public DataResult<Integer> addReleaseReview(@RequestBody @Validated(CommonGroups.addReleaseReviewAuto.class) ReleaseReviewDTO dto) {
        return externalInterfaceService.addReleaseReview(dto);
    }

    /**
     * 重试自动评审
     * @param dto 发布评审单
     * @return 发布评审单ID
     */
    @PostMapping("/retryAutoReview")
    public DataResult<Integer> retryAutoReview(@RequestBody ReleaseReviewDTO dto) {
        return externalInterfaceService.retryAutoReview(dto);
    }
}
