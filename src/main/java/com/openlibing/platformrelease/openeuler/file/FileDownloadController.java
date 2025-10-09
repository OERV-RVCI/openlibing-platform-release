package com.openlibing.platformrelease.openeuler.file;

import com.openlibing.platformrelease.common.aop.ratelimiter.RequestLimiter;
import com.openlibing.platformrelease.openeuler.impl.FileDownloadDelegateImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * FileDownloadController
 *
 * @author jrsgxtc
 * @since 2023/3/13
 */
@RestController
@RequestMapping("/file")
public class FileDownloadController {

    @Autowired
    private FileDownloadDelegateImpl fileDownloadDelegate;

    /**
     * 评审详情导出
     *
     * @param reviewId 评审单id
     * @return Resource
     */
    @RequestLimiter(limit = 10, timeRange = 2)
    @RequestMapping(value = "/reviewDetail/download", method = RequestMethod.POST)
    public Resource reviewDetailDownload(@RequestParam String reviewId, @RequestParam String userId ) {
        return fileDownloadDelegate.reviewDetailDownload(reviewId, userId);
    }
}
