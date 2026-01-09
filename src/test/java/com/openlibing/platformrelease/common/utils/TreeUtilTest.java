/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2025-2026. All rights reserved.
 */

package com.openlibing.platformrelease.common.utils;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TreeUtilTest {

    @Test
    void testListToTreeWithEmptyArray() {
        JSONArray input = new JSONArray();
        JSONArray result = TreeUtil.listToTree(input, "id", "pid", "children");
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testListToTreeWithSingleRootNode() {
        JSONArray input = new JSONArray();
        JSONObject node = new JSONObject();
        node.put("id", "1");
        node.put("pid", "0");
        node.put("name", "Root");
        input.add(node);

        JSONArray result = TreeUtil.listToTree(input, "id", "pid", "children");
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("1", result.getJSONObject(0).getString("id"));
        assertEquals("Root", result.getJSONObject(0).getString("name"));
        assertFalse(result.getJSONObject(0).containsKey("children"));
    }

    @Test
    void testListToTreeWithOneLevelHierarchy() {
        JSONArray input = new JSONArray();
        
        // 根节点
        JSONObject root = new JSONObject();
        root.put("id", "1");
        root.put("pid", "0");
        root.put("name", "Root");
        input.add(root);
        
        // 子节点1
        JSONObject child1 = new JSONObject();
        child1.put("id", "2");
        child1.put("pid", "1");
        child1.put("name", "Child 1");
        input.add(child1);
        
        // 子节点2
        JSONObject child2 = new JSONObject();
        child2.put("id", "3");
        child2.put("pid", "1");
        child2.put("name", "Child 2");
        input.add(child2);

        JSONArray result = TreeUtil.listToTree(input, "id", "pid", "children");
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("1", result.getJSONObject(0).getString("id"));
        
        // 验证子节点
        JSONArray children = result.getJSONObject(0).getJSONArray("children");
        assertNotNull(children);
        assertEquals(2, children.size());
        
        // 验证子节点内容
        boolean hasChild1 = false;
        boolean hasChild2 = false;
        for (int i = 0; i < children.size(); i++) {
            JSONObject child = children.getJSONObject(i);
            if ("2".equals(child.getString("id"))) {
                hasChild1 = true;
                assertEquals("Child 1", child.getString("name"));
            }
            if ("3".equals(child.getString("id"))) {
                hasChild2 = true;
                assertEquals("Child 2", child.getString("name"));
            }
        }
        assertTrue(hasChild1);
        assertTrue(hasChild2);
    }

    @Test
    void testListToTreeWithMultiLevelHierarchy() {
        JSONArray input = new JSONArray();
        
        // 根节点
        JSONObject root = new JSONObject();
        root.put("id", "1");
        root.put("pid", "0");
        root.put("name", "Root");
        input.add(root);
        
        // 一级子节点
        JSONObject child1 = new JSONObject();
        child1.put("id", "2");
        child1.put("pid", "1");
        child1.put("name", "Child 1");
        input.add(child1);
        
        // 二级子节点
        JSONObject grandchild1 = new JSONObject();
        grandchild1.put("id", "3");
        grandchild1.put("pid", "2");
        grandchild1.put("name", "Grandchild 1");
        input.add(grandchild1);
        
        // 三级子节点
        JSONObject greatGrandchild1 = new JSONObject();
        greatGrandchild1.put("id", "4");
        greatGrandchild1.put("pid", "3");
        greatGrandchild1.put("name", "Great Grandchild 1");
        input.add(greatGrandchild1);

        JSONArray result = TreeUtil.listToTree(input, "id", "pid", "children");
        assertNotNull(result);
        assertEquals(1, result.size());
        
        // 验证一级结构
        JSONObject rootNode = result.getJSONObject(0);
        assertEquals("1", rootNode.getString("id"));
        JSONArray level1Children = rootNode.getJSONArray("children");
        assertNotNull(level1Children);
        assertEquals(1, level1Children.size());
        
        // 验证二级结构
        JSONObject level1Child = level1Children.getJSONObject(0);
        assertEquals("2", level1Child.getString("id"));
        JSONArray level2Children = level1Child.getJSONArray("children");
        assertNotNull(level2Children);
        assertEquals(1, level2Children.size());
        
        // 验证三级结构
        JSONObject level2Child = level2Children.getJSONObject(0);
        assertEquals("3", level2Child.getString("id"));
        JSONArray level3Children = level2Child.getJSONArray("children");
        assertNotNull(level3Children);
        assertEquals(1, level3Children.size());
        
        // 验证四级结构
        JSONObject level3Child = level3Children.getJSONObject(0);
        assertEquals("4", level3Child.getString("id"));
        assertFalse(level3Child.containsKey("children"));
    }

    @Test
    void testListToTreeWithMultipleRootNodes() {
        JSONArray input = new JSONArray();
        
        // 根节点1
        JSONObject root1 = new JSONObject();
        root1.put("id", "1");
        root1.put("pid", "0");
        root1.put("name", "Root 1");
        input.add(root1);
        
        // 根节点2
        JSONObject root2 = new JSONObject();
        root2.put("id", "2");
        root2.put("pid", "0");
        root2.put("name", "Root 2");
        input.add(root2);
        
        // 子节点
        JSONObject child = new JSONObject();
        child.put("id", "3");
        child.put("pid", "1");
        child.put("name", "Child of Root 1");
        input.add(child);

        JSONArray result = TreeUtil.listToTree(input, "id", "pid", "children");
        assertNotNull(result);
        assertEquals(2, result.size());
        
        // 验证根节点1
        JSONObject resultRoot1 = result.getJSONObject(0);
        assertEquals("1", resultRoot1.getString("id"));
        assertEquals("Root 1", resultRoot1.getString("name"));
        JSONArray children1 = resultRoot1.getJSONArray("children");
        assertNotNull(children1);
        assertEquals(1, children1.size());
        assertEquals("3", children1.getJSONObject(0).getString("id"));
        
        // 验证根节点2
        JSONObject resultRoot2 = result.getJSONObject(1);
        assertEquals("2", resultRoot2.getString("id"));
        assertEquals("Root 2", resultRoot2.getString("name"));
        assertFalse(resultRoot2.containsKey("children"));
    }

    @Test
    void testListToTreeWithDifferentKeyNames() {
        JSONArray input = new JSONArray();
        
        // 根节点
        JSONObject root = new JSONObject();
        root.put("key", "1");
        root.put("parentKey", "0");
        root.put("name", "Root");
        input.add(root);
        
        // 子节点
        JSONObject child = new JSONObject();
        child.put("key", "2");
        child.put("parentKey", "1");
        child.put("name", "Child");
        input.add(child);

        JSONArray result = TreeUtil.listToTree(input, "key", "parentKey", "subNodes");
        assertNotNull(result);
        assertEquals(1, result.size());
        
        // 验证根节点
        JSONObject resultRoot = result.getJSONObject(0);
        assertEquals("1", resultRoot.getString("key"));
        assertEquals("Root", resultRoot.getString("name"));
        
        // 验证子节点
        JSONArray children = resultRoot.getJSONArray("subNodes");
        assertNotNull(children);
        assertEquals(1, children.size());
        assertEquals("2", children.getJSONObject(0).getString("key"));
        assertEquals("Child", children.getJSONObject(0).getString("name"));
    }

    @Test
    void testListToTreeWithInvalidJSONObject() {
        JSONArray input = new JSONArray();
        
        // 有效的JSONObject
        JSONObject validNode = new JSONObject();
        validNode.put("id", "1");
        validNode.put("pid", "0");
        validNode.put("name", "Valid Node");
        input.add(validNode);
        
        // 添加一个无效的对象（不是JSONObject）
        input.add("invalid node");

        JSONArray result = TreeUtil.listToTree(input, "id", "pid", "children");
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("1", result.getJSONObject(0).getString("id"));
    }
}
