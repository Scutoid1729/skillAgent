package com.pixel.skillagent;

import org.eclipse.jgit.diff.RawText;
import org.eclipse.jgit.diff.RawTextComparator;
import org.eclipse.jgit.merge.MergeAlgorithm;
import org.eclipse.jgit.merge.MergeResult;
import org.eclipse.jgit.merge.MergeFormatter;

import java.io.ByteArrayOutputStream;

/**
 * 实际业务场景演示 - 技能配置同步
 */
public class BusinessScenarioDemo {

    public static void main(String[] args) throws Exception {
        System.out.println("=== 实际业务场景演示：技能配置同步 ===\n");
        
        // 模拟真实的技能配置内容
        String baseVersion = createBaseSkillConfig();
        String localEditedVersion = createLocalEditedVersion();
        String remoteUpdatedVersion = createRemoteUpdatedVersion();
        
        System.out.println("【基础版本（上次同步的版本）】:");
        System.out.println(baseVersion);
        System.out.println("\n" + new String(new char[60]).replace("\0", "=") + "\n");
        
        System.out.println("【本地编辑版本（aiopmng 中的当前版本）】:");
        System.out.println(localEditedVersion);
        System.out.println("\n" + new String(new char[60]).replace("\0", "=") + "\n");
        
        System.out.println("【远程更新版本（mcpfactory 新发布的版本）】:");
        System.out.println(remoteUpdatedVersion);
        System.out.println("\n" + new String(new char[60]).replace("\0", "=") + "\n");
        
        // 执行合并
        String mergedResult = mergeSkillContent(baseVersion, localEditedVersion, remoteUpdatedVersion);
        
        System.out.println("【合并后的结果】:");
        System.out.println(mergedResult);
        System.out.println("\n" + new String(new char[60]).replace("\0", "=") + "\n");
        
        // 检查是否有冲突
        boolean hasConflict = mergedResult.contains("<<<<<<<");
        
        if (hasConflict) {
            System.out.println("⚠️  检测到冲突！需要人工介入处理。");
            System.out.println("冲突标记已自动插入到文本中，格式如下：");
            System.out.println("  <<<<<<< aiopmng (Local)");
            System.out.println("  本地修改内容");
            System.out.println("  =======");
            System.out.println("  远程修改内容");
            System.out.println("  >>>>>>> mcpfactory (Remote)");
        } else {
            System.out.println("✅ 合并成功！无冲突。");
        }
        
        System.out.println("\n=== 演示完成 ===");
    }
    
    private static String createBaseSkillConfig() {
        return "# Python 编程技能配置\n" +
               "skill_name: Python Programming\n" +
               "difficulty: intermediate\n" +
               "duration_hours: 40\n" +
               "prerequisites:\n" +
               "  - basic_programming\n" +
               "learning_objectives:\n" +
               "  - syntax_fundamentals\n" +
               "  - oop_concepts\n" +
               "  - file_operations\n" +
               "modules:\n" +
               "  - name: Introduction\n" +
               "    lessons: 5\n" +
               "  - name: Advanced Topics\n" +
               "    lessons: 8";
    }
    
    private static String createLocalEditedVersion() {
        // 本地优化了教学内容，增加了课时，添加了新的学习目标
        return "# Python 编程技能配置\n" +
               "skill_name: Python Programming\n" +
               "difficulty: advanced\n" +  // 本地调整为高级
               "duration_hours: 50\n" +    // 本地增加课时
               "prerequisites:\n" +
               "  - basic_programming\n" +
               "learning_objectives:\n" +
               "  - syntax_fundamentals\n" +
               "  - oop_concepts\n" +
               "  - file_operations\n" +
               "  - data_analysis_basics\n" +  // 本地新增
               "modules:\n" +
               "  - name: Introduction\n" +
               "    lessons: 5\n" +
               "  - name: Advanced Topics\n" +
               "    lessons: 10\n" +  // 本地增加课程数
               "  - name: Data Analysis\n" +  // 本地新增模块
               "    lessons: 5";
    }
    
    private static String createRemoteUpdatedVersion() {
        // 工厂端发布了新版本，更新了前置要求和版本号
        return "# Python 编程技能配置\n" +
               "skill_name: Python Programming\n" +
               "difficulty: intermediate\n" +
               "duration_hours: 40\n" +
               "prerequisites:\n" +
               "  - python_basic_syntax\n" +  // 工厂端修改为更具体的要求
               "  - computer_science_fundamentals\n" +  // 工厂端新增
               "learning_objectives:\n" +
               "  - syntax_fundamentals\n" +
               "  - oop_concepts\n" +
               "  - file_operations\n" +
               "modules:\n" +
               "  - name: Introduction\n" +
               "    lessons: 5\n" +
               "  - name: Advanced Topics\n" +
               "    lessons: 8\n" +
               "version: 2.0\n" +  // 工厂端添加版本号
               "last_updated: 2026-03-05";  // 工厂端添加更新日期
    }
    
    /**
     * 执行三方合并的核心方法
     */
    private static String mergeSkillContent(String base, String local, String remote) throws Exception {
        RawText baseText = new RawText(base.getBytes("UTF-8"));
        RawText localText = new RawText(local.getBytes("UTF-8"));
        RawText remoteText = new RawText(remote.getBytes("UTF-8"));

        MergeAlgorithm mergeAlg = new MergeAlgorithm();
        MergeResult<RawText> result = mergeAlg.merge(
            RawTextComparator.DEFAULT, 
            baseText, 
            localText, 
            remoteText
        );

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        MergeFormatter formatter = new MergeFormatter();
        
        formatter.formatMerge(
            out, 
            result, 
            "Base", 
            "aiopmng (Local)", 
            "mcpfactory (Remote)", 
            "UTF-8"
        );
        
        return out.toString("UTF-8");
    }
}
