package com.openlibing.platformrelease.openeuler.entity.po;

import lombok.Getter;
import lombok.Setter;

/**
 * 文件发布 repo reindex Model
 *
 * @Author xiongfengbo
 * @since 2022/06/01
 */
@Getter
@Setter
public class RepoIndex {
    private String repoPath;
    private String indexType;
}
