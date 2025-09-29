package com.openlibing.platformrelease.openeuler.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * sca微服务接口调用
 */
@FeignClient(name = "openlibing-sca")
public interface ScaClient {

    @GetMapping("/openlibing-sca/open/scan/repos")
    Map<String, Object> getScanByCommunity(
            @RequestParam(value = "community") String community,
            @RequestParam(value = "pageNo") int pageNo,
            @RequestParam(value = "pageSize") int pageSize,
            @RequestParam(value = "repositoryType", required = false) String repositoryType,
            @RequestParam(value = "platform", required = false) String platform,
            @RequestParam(value = "repository", required = false) String repository,
            @RequestParam(value = "sortColumn", required = false) String sortColumn,
            @RequestParam(value = "sortOrder", required = false) String sortOrder
    );
}
