package com.openlibing.platformrelease.openeuler.controller;

import com.openlibing.platformrelease.openeuler.delegate.ExternalinterfaceDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.CallbackResultModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/majun-platform-release/publish/externalInterface")
public class ExternalinterfaceController {

    @Autowired
    private ExternalinterfaceDelegate userExternalinterfaceDelegate;

    @RequestMapping(value = "/queryReleaseVersion",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse queryReleaseVersion(){

        return userExternalinterfaceDelegate.queryReleaseVersion();
    }


    @RequestMapping(value = "/saveCveCallbackResult",
        produces = { "application/json" }, 
        consumes = { "application/json" },
        method = RequestMethod.POST)
    public MultiResponse saveCveCallbackResult( @RequestBody CallbackResultModel callbackResultModel){

        return userExternalinterfaceDelegate.saveCveCallbackResult(callbackResultModel);
    }

}
