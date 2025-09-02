package com.openlibing.platformrelease.openeuler.entity.po;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * PublishResultPO
 *
 * @Author xiongfengbo
 * @since 2022/06/06
 */
@Getter
@Setter
public class PublishResultPO {
    private String message;
    private String result;
    private List<PublishFilePO> files;
}
