/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import org.jsoup.safety.Safelist;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DefenseXssUtilTest {

    @Test
    void testHtmlStrWithNullInput() {
        String result = DefenseXssUtil.htmlStr(null, null);
        assertNull(result);
    }

    @Test
    void testHtmlStrWithEmptyInput() {
        String result = DefenseXssUtil.htmlStr("", null);
        assertEquals("", result);
    }

    @Test
    void testHtmlStrWithBlankInput() {
        String result = DefenseXssUtil.htmlStr("   ", null);
        assertEquals("   ", result);
    }

    @Test
    void testHtmlStrWithNonHtmlContent() {
        String content = "This is a plain text without any HTML tags";
        String result = DefenseXssUtil.htmlStr(content, null);
        assertEquals(content, result);
    }

    @Test
    void testHtmlStrWithSafeHtmlContent() {
        String content = "<p>This is a <strong>safe</strong> HTML content with <a href='https://example.com'>link</a>.</p>";
        String result = DefenseXssUtil.htmlStr(content, null);
        
        assertNotNull(result);
        assertTrue(result.contains("<p>"));
        assertTrue(result.contains("<strong>safe</strong>"));
        assertFalse(result.contains("<a href='https://example.com'>link</a>"));
    }

    @Test
    void testHtmlStrWithXssAttack() {
        String content = "<script>alert('XSS')</script><p>Safe content</p>";
        String result = DefenseXssUtil.htmlStr(content, null);
        
        assertNotNull(result);
        assertFalse(result.contains("<script>"));
        assertFalse(result.contains("alert('XSS')"));
        assertFalse(result.contains("&lt;script&gt;alert('XSS')&lt;/script&gt;"));
        assertTrue(result.contains("<p>Safe content</p>"));
    }

    @Test
    void testHtmlStrWithImgTag() {
        String content = "<p>Image: <img src='test.jpg' alt='Test Image'></p>";
        String result = DefenseXssUtil.htmlStr(content, null);
        
        assertNotNull(result);
        assertFalse(result.contains("<img src='test.jpg' alt='Test Image'>"));
    }

    @Test
    void testHtmlStrWithCustomSafelist() {
        Safelist customSafelist = Safelist.basic()
            .addTags("p", "strong")
            .removeTags("a");
        
        String content = "<p>This is a <strong>test</strong> with <a href='https://example.com'>link</a>.</p>";
        String result = DefenseXssUtil.htmlStr(content, customSafelist);
        
        assertNotNull(result);
        assertTrue(result.contains("<p>"));
        assertTrue(result.contains("<strong>test</strong>"));
        assertFalse(result.contains("<a href='https://example.com'>link</a>"));
        assertFalse(result.contains("&lt;a href='https://example.com'&gt;link&lt;/a&gt;"));
    }

    @Test
    void testHtmlStrWithNullSafelist() {
        String content = "<p>Test content with <img src='test.jpg'> and <script>alert('XSS')</script></p>";
        String result = DefenseXssUtil.htmlStr(content, null);
        
        assertNotNull(result);
        assertTrue(result.contains("<p>"));
        assertFalse(result.contains("<img src='test.jpg'>"));
        assertFalse(result.contains("<script>"));
        assertFalse(result.contains("&lt;script&gt;alert('XSS')&lt;/script&gt;"));
    }

    @Test
    void testHtmlStrWithMixedContent() {
        String content = "<div class='test'><p>Safe <strong>content</strong></p><script>alert('XSS')</script><img src='test.png'></div>";
        String result = DefenseXssUtil.htmlStr(content, null);
        
        assertNotNull(result);
        assertFalse(result.contains("<div class='test'>"));
        assertFalse(result.contains("<p>Safe <strong>content</strong></p>"));
        assertFalse(result.contains("<script>"));
        assertTrue(result.contains("&lt;script&gt;alert('XSS')&lt;/script&gt;"));
        assertFalse(result.contains("<img src='test.png'>"));
    }

    @Test
    void testHtmlStrWithTableContent() {
        String content = "<table><tr><th>Header</th></tr><tr><td>Data</td></tr></table>";
        String result = DefenseXssUtil.htmlStr(content, DefenseXssUtil.getSafeList());
        
        assertNotNull(result);
        assertTrue(result.contains("<table>"));
        assertTrue(result.contains("<tr>"));
        assertTrue(result.contains("<th>Header</th>"));
        assertTrue(result.contains("<td>Data</td>"));
    }

    @Test
    void testHtmlStrWithHeadingContent() {
        String content = "<h1>Heading 1</h1><h2>Heading 2</h2><h3>Heading 3</h3>";
        String result = DefenseXssUtil.htmlStr(content, DefenseXssUtil.getSafeList());
        
        assertNotNull(result);
        assertTrue(result.contains("<h1>Heading 1</h1>"));
        assertTrue(result.contains("<h2>Heading 2</h2>"));
        assertTrue(result.contains("<h3>Heading 3</h3>"));
    }

    @Test
    void testHtmlStrWithListContent() {
        String content = "<ul><li>Item 1</li><li>Item 2</li></ul><ol><li>Ordered 1</li><li>Ordered 2</li></ol>";
        String result = DefenseXssUtil.htmlStr(content, DefenseXssUtil.getSafeList());
        
        assertNotNull(result);
        assertTrue(result.contains("<ul>"));
        assertTrue(result.contains("<li>Item 1</li>"));
        assertTrue(result.contains("<ol>"));
        assertTrue(result.contains("<li>Ordered 1</li>"));
    }

    @Test
    void testHtmlStrWithStyleAttributes() {
        String content = "<p style='color: red;'>Red text</p><div class='container'>Container</div>";
        String result = DefenseXssUtil.htmlStr(content, DefenseXssUtil.getSafeList());
        
        assertNotNull(result);
        assertFalse(result.contains("<p style='color: red;'>Red text</p>"));
        assertFalse(result.contains("<div class='container'>Container</div>"));
    }

    @Test
    void testHtmlStrWithMixedSafeAndUnsafeTags() {
        String content = "<p>Safe</p><script>alert('XSS')</script><strong>Content</strong><iframe src='evil.com'></iframe>";
        String result = DefenseXssUtil.htmlStr(content, DefenseXssUtil.getSafeList());
        
        assertNotNull(result);
        assertTrue(result.contains("<p>Safe</p>"));
        assertTrue(result.contains("<strong>Content</strong>"));
        assertFalse(result.contains("<script>"));
        assertFalse(result.contains("<iframe>"));
        assertTrue(result.contains("&lt;script&gt;alert('XSS')&lt;/script&gt;"));
        assertFalse(result.contains("&lt;iframe src='evil.com'&gt;&lt;/iframe&gt;"));
    }
}
