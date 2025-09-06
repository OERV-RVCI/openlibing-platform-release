package com.openlibing.platformrelease.openeuler.delegate;

import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.CallbackResultModel;

public interface ExternalinterfaceDelegate {

    MultiResponse queryReleaseVersion();

    MultiResponse saveCveCallbackResult(CallbackResultModel callbackResultModel);
}
