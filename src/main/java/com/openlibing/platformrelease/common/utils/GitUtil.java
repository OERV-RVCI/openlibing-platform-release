/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2025. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import org.eclipse.jgit.api.CloneCommand;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.stream.Stream;

@Slf4j
public class GitUtil {
    @Data
    public static class GitInfo {
        private String gitUrl;
        private String gitUserName;
        private String gitCommitId;
        private String gitToken;
        private String gitTagName;
    }

    public static String gitCloneRepository(String localPath, GitInfo gitInfo) throws IOException {
        Path path = Paths.get(localPath);
        if (path.toFile().exists()) {
            if (path.toFile().isDirectory()) {
                // 目录的话先删除目录下所有文件
                try (Stream<Path> pathStream = Files.walk(path)) {
                    Stream<File> fileStream = pathStream.sorted(Comparator.reverseOrder()).map(Path::toFile);
                    fileStream.forEach(file -> {
                        boolean delete = file.delete();
                        if (!delete) {
                            log.info("name {} delete failed", file.getName());
                        }
                    });
                } catch (IOException e) {
                    log.error("git clone delete file {} failed:{}", localPath, e.getMessage());
                    throw new IOException(e);
                }
            }
            // 删除自身目录
            path.toFile().delete();
        }
        String name = getRepoName(gitInfo.gitUrl);
        Path clonePath = Paths.get(path.toFile().getAbsolutePath(), name);
        CloneCommand cloneCommand = Git.cloneRepository()
            .setURI(gitInfo.gitUrl)
            .setBranch(gitInfo.getGitTagName())
            .setDirectory(clonePath.toFile());
        UsernamePasswordCredentialsProvider usernamePasswordCredentialsProvider
            = new UsernamePasswordCredentialsProvider(gitInfo.getGitUserName(), gitInfo.gitToken);
        cloneCommand.setCredentialsProvider(usernamePasswordCredentialsProvider);

        try (Git git = cloneCommand.call()) {
            log.info("clone repo {}/{} to {} success.", gitInfo.getGitUrl(), gitInfo.getGitTagName(), localPath);
        } catch (GitAPIException e) {
            log.info("clone repo {}/{} to {} failed.", gitInfo.getGitUrl(), gitInfo.getGitTagName(), localPath);
        }
        return clonePath.toFile().getAbsolutePath();
    }

    private static String getRepoName(String gitUrl) {
        if (gitUrl.endsWith(".git")) {
            gitUrl = gitUrl.substring(0, gitUrl.length() - 4);
        }
        String[] parts = gitUrl.split("/");
        if (parts.length == 0) {
            return gitUrl;
        }
        return parts[parts.length -1];
    }
}
