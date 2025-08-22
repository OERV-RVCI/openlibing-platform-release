package com.openlibing.platformrelease.common.utils;

import lombok.extern.slf4j.Slf4j;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * 执行CMD命令
 */
@Slf4j
public class ExecCmdUtil {

    public static String executeCmdArray(String[] cmdArray) throws IOException {
        return executeCmd(String.join(" ", cmdArray));
    }

    public static String executeCmd(String cmd) throws IOException {
        log.info("cmd: {}", cmd);
        Process process = Runtime.getRuntime().exec(cmd);
        try (BufferedInputStream bis = new BufferedInputStream(process.getInputStream());
             InputStreamReader sReader = new InputStreamReader(bis, StandardCharsets.UTF_8);
             BufferedReader bReader = new BufferedReader(sReader)) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = bReader.readLine()) != null) {
                sb.append(line);
                sb.append(System.lineSeparator());
            }
            bReader.close();
            process.destroy();
            log.info("output: {}", sb);
            return sb.toString();
        } catch (Exception e) {
            log.error("executeCmd errInfo is {}", e.getMessage());
            return null;
        }
    }

}
