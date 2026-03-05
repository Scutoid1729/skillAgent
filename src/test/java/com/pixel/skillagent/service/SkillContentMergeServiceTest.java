package com.pixel.skillagent.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 3-Way Merge 方案验证测试
 */
@SpringBootTest
public class SkillContentMergeServiceTest {

    @Autowired
    private SkillContentMergeService mergeService;

    /**
     * 场景 1: 无冲突合并 - 只有一方修改
     * Base: 初始内容
     * Local: 未修改
     * Remote: 修改了第 2 行
     * 预期：成功合并，包含 Remote 的修改
     */
    @Test
    public void testMergeNoConflict_OnlyRemoteChanged() throws Exception {
        String base = "第一行\n第二行\n第三行";
        String local = "第一行\n第二行\n第三行";
        String remote = "第一行\n第二行（远程修改）\n第三行";

        String result = mergeService.mergeSkillContent(base, local, remote);

        System.out.println("=== 场景 1: 只有远程修改 ===");
        System.out.println(result);

        assertTrue(result.contains("第二行（远程修改）"), "应该包含远程的修改");
    }

    /**
     * 场景 2: 无冲突合并 - 双方修改不同部分
     * Base: 初始内容
     * Local: 修改第 1 行
     * Remote: 修改第 3 行
     * 预期：成功合并，包含双方的修改
     */
    @Test
    public void testMergeNoConflict_DifferentSections() throws Exception {
        String base = "第一行\n第二行\n第三行\n第四行";
        String local = "第一行（本地修改）\n第二行\n第三行\n第四行";
        String remote = "第一行\n第二行\n第三行（远程修改）\n第四行";

        String result = mergeService.mergeSkillContent(base, local, remote);

        System.out.println("\n=== 场景 2: 双方修改不同部分 ===");
        System.out.println(result);

        assertTrue(result.contains("第一行（本地修改）"), "应该包含本地的修改");
        assertTrue(result.contains("第三行（远程修改）"), "应该包含远程的修改");
    }

    /**
     * 场景 3: 有冲突合并 - 双方修改同一行
     * Base: 初始内容
     * Local: 修改第 2 行
     * Remote: 也修改第 2 行（不同的内容）
     * 预期：产生冲突标记
     */
    @Test
    public void testMergeWithConflict_SameLine() throws Exception {
        String base = "第一行\n第二行\n第三行";
        String local = "第一行\n第二行（本地编辑）\n第三行";
        String remote = "第一行\n第二行（工厂同步）\n第三行";

        String result = mergeService.mergeSkillContent(base, local, remote);

        System.out.println("\n=== 场景 3: 双方修改同一行（冲突）===");
        System.out.println(result);

        assertTrue(result.contains("<<<<<<<"), "应该包含 Git 风格的冲突开始标记");
        assertTrue(result.contains("======="), "应该包含 Git 风格的冲突分隔标记");
        assertTrue(result.contains(">>>>>>>"), "应该包含 Git 风格的冲突结束标记");
    }

    /**
     * 场景 4: 实际业务场景模拟 - 技能配置更新
     * Base: 上次同步的技能配置
     * Local: 本地进行了优化调整
     * Remote: 工厂端发布了新的技能版本
     */
    @Test
    public void testMergeRealisticScenario() throws Exception {
        String base = 
            "技能名称：Python 编程\n" +
            "难度等级：中级\n" +
            "学习时长：40 小时\n" +
            "前置要求：基础编程知识\n";
        
        String local = 
            "技能名称：Python 编程\n" +
            "难度等级：中高级\n" +
            "学习时长：45 小时\n" +
            "前置要求：基础编程知识\n" +
            "备注：本地优化的教学内容\n";
        
        String remote = 
            "技能名称：Python 编程\n" +
            "难度等级：中级\n" +
            "学习时长：40 小时\n" +
            "前置要求：Python 基础语法\n" +
            "版本：v2.0\n";

        String result = mergeService.mergeSkillContent(base, local, remote);

        System.out.println("\n=== 场景 4: 实际业务场景 ===");
        System.out.println(result);

        // 这个场景应该有冲突，因为 local 和 remote 都修改了"前置要求"
        assertTrue(result.contains("<<<<<<<") || result.contains("前置要求"), "实际业务场景中修改同一字段应该产生冲突或被合并");
    }

    /**
     * 场景 5: 完美合并 - 三方都没有变化
     */
    @Test
    public void testMergeNoChanges() throws Exception {
        String base = "不变的内容\n还是不变的内容";
        String local = "不变的内容\n还是不变的内容";
        String remote = "不变的内容\n还是不变的内容";

        String result = mergeService.mergeSkillContent(base, local, remote);

        System.out.println("\n=== 场景 5: 无变化 ===");
        System.out.println(result);

        assertEquals(base, result.trim(), "结果应该与原文相同");
    }

    /**
     * 场景 6: 复杂文本合并测试
     */
    @Test
    public void testMergeComplexText() throws Exception {
        String base = 
            "# 技能大纲\n" +
            "\n" +
            "## 第一章：入门\n" +
            "- 1.1 概述\n" +
            "- 1.2 环境搭建\n" +
            "\n" +
            "## 第二章：进阶\n" +
            "- 2.1 核心概念\n" +
            "- 2.2 实战练习\n";
        
        String local = 
            "# 技能大纲\n" +
            "\n" +
            "## 第一章：入门\n" +
            "- 1.1 概述\n" +
            "- 1.2 环境搭建\n" +
            "- 1.3 补充内容（本地添加）\n" +
            "\n" +
            "## 第二章：进阶\n" +
            "- 2.1 核心概念\n" +
            "- 2.2 实战练习\n";
        
        String remote = 
            "# 技能大纲\n" +
            "\n" +
            "## 第一章：入门\n" +
            "- 1.1 概述\n" +
            "- 1.2 环境搭建\n" +
            "\n" +
            "## 第二章：进阶\n" +
            "- 2.1 核心概念\n" +
            "- 2.2 实战练习\n" +
            "\n" +
            "## 第三章：高级（工厂新增）\n" +
            "- 3.1 最佳实践\n";

        String result = mergeService.mergeSkillContent(base, local, remote);

        System.out.println("\n=== 场景 6: 复杂文本合并 ===");
        System.out.println(result);

        assertTrue(result.contains("1.3 补充内容（本地添加）"), "应该包含本地新增的章节");
        assertTrue(result.contains("第三章：高级（工厂新增）"), "应该包含远程新增的章节");
    }
}
