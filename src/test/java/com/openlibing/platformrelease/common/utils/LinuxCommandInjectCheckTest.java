/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LinuxCommandInjectCheckTest {

    @Test
    void testCheckCommand_WindowsOS() {
        // Mock Windows OS
        String originalOsName = System.getProperty("os.name");
        System.setProperty("os.name", "Windows");

        try {
            // Should return true on Windows regardless of command content
            assertTrue(LinuxCommandInjectCheck.checkCommand("ls -la"));
            assertTrue(LinuxCommandInjectCheck.checkCommand("ls | rm -rf /"));
        } finally {
            // Restore original OS name
            System.setProperty("os.name", originalOsName);
        }
    }

    @Test
    void testCheckCommand_NullCommand() {
        // Mock non-Windows OS
        String originalOsName = System.getProperty("os.name");
        System.setProperty("os.name", "Linux");

        try {
            // Should return true for safe commands
            assertFalse(LinuxCommandInjectCheck.checkCommand(null));
        } finally {
            // Restore original OS name
            System.setProperty("os.name", originalOsName);
        }
    }

    @Test
    void testCheckCommand_SafeCommand() {
        // Mock non-Windows OS
        String originalOsName = System.getProperty("os.name");
        System.setProperty("os.name", "Linux");

        try {
            // Should return true for safe commands
            assertTrue(LinuxCommandInjectCheck.checkCommand("ls -la"));
            assertTrue(LinuxCommandInjectCheck.checkCommand("mkdir test"));
            assertTrue(LinuxCommandInjectCheck.checkCommand("echo hello"));
        } finally {
            // Restore original OS name
            System.setProperty("os.name", originalOsName);
        }
    }

    @Test
    void testCheckCommand_InjectionCommand() {
        // Mock non-Windows OS
        String originalOsName = System.getProperty("os.name");
        System.setProperty("os.name", "Linux");

        try {
            // Should return false for commands with injection characters
            assertFalse(LinuxCommandInjectCheck.checkCommand("ls | rm -rf /"));
            assertFalse(LinuxCommandInjectCheck.checkCommand("ls ; rm -rf /"));
            assertFalse(LinuxCommandInjectCheck.checkCommand("ls & rm -rf /"));
            assertFalse(LinuxCommandInjectCheck.checkCommand("ls $HOME"));
            assertFalse(LinuxCommandInjectCheck.checkCommand("ls > output.txt"));
            assertFalse(LinuxCommandInjectCheck.checkCommand("ls < input.txt"));
            assertFalse(LinuxCommandInjectCheck.checkCommand("ls `date`"));
            assertFalse(LinuxCommandInjectCheck.checkCommand("ls !"));
            assertFalse(LinuxCommandInjectCheck.checkCommand("ls #comment"));
            assertFalse(LinuxCommandInjectCheck.checkCommand("ls (test)"));
            assertFalse(LinuxCommandInjectCheck.checkCommand("ls {test}"));
            assertFalse(LinuxCommandInjectCheck.checkCommand("ls\nrm -rf /"));
            assertFalse(LinuxCommandInjectCheck.checkCommand("ls \\test"));
        } finally {
            // Restore original OS name
            System.setProperty("os.name", originalOsName);
        }
    }
}
