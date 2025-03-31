package com.openlibing.business.controller;


import com.openlibing.business.dto.base.ReleaseReviewDTO;
import com.openlibing.business.service.ExternalInterfaceService;
import com.openlibing.business.validatedGroup.CommonGroups;
import com.openlibing.common.domain.DataResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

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
    public DataResult addReleaseReview(@RequestBody @Validated(CommonGroups.addReleaseReviewAuto.class) ReleaseReviewDTO dto) {
        return externalInterfaceService.addReleaseReview(dto);
    }

}
