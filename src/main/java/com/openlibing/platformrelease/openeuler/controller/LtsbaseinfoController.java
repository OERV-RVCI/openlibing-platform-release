package com.openlibing.platformrelease.openeuler.controller;

import com.openlibing.platformrelease.openeuler.delegate.LtsbaseinfoDelegate;
import com.openlibing.platformrelease.openeuler.entity.MultiResponse;
import com.openlibing.platformrelease.openeuler.entity.model.lts.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/publish/ltsBaseInfo")
public class LtsbaseinfoController {

    @Autowired
    private LtsbaseinfoDelegate userLtsbaseinfoDelegate;

    @RequestMapping(value = "/addLtsReview", method = RequestMethod.POST)
    public MultiResponse addLtsReview(@RequestBody LtsReviewItems ltsReviewItems, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.addLtsReview(ltsReviewItems, userId);
    }


    @RequestMapping(value = "/addLtsReviewSig", method = RequestMethod.POST)
    public MultiResponse addLtsReviewSig(@RequestBody LtsReviewSigModel ltsReviewSigModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.addLtsReviewSig(ltsReviewSigModel, userId);
    }


    @RequestMapping(value = "/addLtsReviewSigMember", method = RequestMethod.POST)
    public MultiResponse addLtsReviewSigMember(@RequestBody LtsReviewSigMemberModel ltsReviewSigMemberModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.addLtsReviewSigMember(ltsReviewSigMemberModel, userId);
    }


    @RequestMapping(value = "/addLtsReviewVersion", method = RequestMethod.POST)
    public MultiResponse addLtsReviewVersion(@RequestBody LtsReviewVersionModel ltsReviewVersionModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.addLtsReviewVersion(ltsReviewVersionModel, userId);
    }


    @RequestMapping(value = "/deleteLtsReviewByReviewId", method = RequestMethod.POST)
    public MultiResponse deleteLtsReviewByReviewId( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.deleteLtsReviewByReviewId(reviewId, userId);
    }


    @RequestMapping(value = "/deleteLtsReviewSigById", method = RequestMethod.POST)
    public MultiResponse deleteLtsReviewSigById( @RequestParam(value = "sigId", required = true) String sigId, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.deleteLtsReviewSigById(sigId, userId);
    }


    @RequestMapping(value = "/deleteLtsReviewSigMemberById", method = RequestMethod.POST)
    public MultiResponse deleteLtsReviewSigMemberById( @RequestParam(value = "sigMemberId", required = true) String sigMemberId, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.deleteLtsReviewSigMemberById(sigMemberId, userId);
    }


    @RequestMapping(value = "/deleteLtsReviewVersionById", method = RequestMethod.POST)
    public MultiResponse deleteLtsReviewVersionById( @RequestParam(value = "versionId", required = true) String versionId, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.deleteLtsReviewVersionById(versionId, userId);
    }


    @RequestMapping(value = "/getAllLtsReviewVersions", method = RequestMethod.POST)
    public MultiResponse getAllLtsReviewVersions( @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.getAllLtsReviewVersions(userId);
    }


    @RequestMapping(value = "/getLtsReviewByReviewId", method = RequestMethod.POST)
    public MultiResponse getLtsReviewByReviewId( @RequestParam(value = "reviewId", required = true) String reviewId, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.getLtsReviewByReviewId(reviewId, userId);
    }


    @RequestMapping(value = "/getLtsReviewFieldItems", method = RequestMethod.POST)
    public MultiResponse getLtsReviewFieldItems(@RequestBody LtsReviewFieldItemModel ltsReviewFieldItemModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.getLtsReviewFieldItems(ltsReviewFieldItemModel, userId);
    }


    @RequestMapping(value = "/getLtsReviewFields", method = RequestMethod.POST)
    public MultiResponse getLtsReviewFields( @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.getLtsReviewFields(userId);
    }


    @RequestMapping(value = "/getLtsReviewList", method = RequestMethod.POST)
    public MultiResponse getLtsReviewList( @RequestParam(value = "userId", required = true) String userId, @RequestBody LtsReviewItems ltsQueryInfo){

        return userLtsbaseinfoDelegate.getLtsReviewList(userId, ltsQueryInfo);
    }


    @RequestMapping(value = "/getLtsReviewSigMembers", method = RequestMethod.POST)
    public MultiResponse getLtsReviewSigMembers( @RequestBody LtsReviewSigMemberModel ltsReviewSigMemberModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.getLtsReviewSigMembers(ltsReviewSigMemberModel, userId);
    }


    @RequestMapping(value = "/getLtsReviewSigs", method = RequestMethod.POST)
    public MultiResponse getLtsReviewSigs( @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.getLtsReviewSigs(userId);
    }


    @RequestMapping(value = "/getLtsReviewVersionList", method = RequestMethod.POST)
    public MultiResponse getLtsReviewVersionList( @RequestBody LtsReviewVersionModel ltsReviewVersionModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.getLtsReviewVersionList(ltsReviewVersionModel, userId);
    }


    @RequestMapping(value = "/modifyLtsReview", method = RequestMethod.POST)
    public MultiResponse modifyLtsReview( @RequestBody LtsReviewItems ltsReviewItems, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.modifyLtsReview(ltsReviewItems, userId);
    }


    @RequestMapping(value = "/modifyLtsReviewFieldItem", method = RequestMethod.POST)
    public MultiResponse modifyLtsReviewFieldItem( @RequestBody LtsReviewFieldItemModel ltsReviewFieldItemModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.modifyLtsReviewFieldItem(ltsReviewFieldItemModel, userId);
    }


    @RequestMapping(value = "/modifyLtsReviewSig", method = RequestMethod.POST)
    public MultiResponse modifyLtsReviewSig( @RequestBody LtsReviewSigModel ltsReviewSigModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.modifyLtsReviewSig(ltsReviewSigModel, userId);
    }


    @RequestMapping(value = "/modifyLtsReviewSigMember", method = RequestMethod.POST)
    public MultiResponse modifyLtsReviewSigMember( @RequestBody LtsReviewSigMemberModel ltsReviewSigModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.modifyLtsReviewSigMember(ltsReviewSigModel, userId);
    }


    @RequestMapping(value = "/modifyLtsReviewVersion", method = RequestMethod.POST)
    public MultiResponse modifyLtsReviewVersion( @RequestBody LtsReviewVersionModel ltsReviewVersionModel, @RequestParam(value = "userId", required = true) String userId){

        return userLtsbaseinfoDelegate.modifyLtsReviewVersion(ltsReviewVersionModel, userId);
    }

}
