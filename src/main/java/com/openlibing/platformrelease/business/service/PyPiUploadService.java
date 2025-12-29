/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2025. All rights reserved.
 */

package com.openlibing.platformrelease.business.service;

import com.openlibing.platformrelease.business.service.impl.PyPiUploadServiceImpl;

import java.io.IOException;
import java.util.List;

public interface PyPiUploadService {
    List<PyPiUploadServiceImpl.UploadResult> upload(List<String> packagePaths, PyPiUploadServiceImpl.PypiInfo pypiInfo)
        throws IOException;
}
