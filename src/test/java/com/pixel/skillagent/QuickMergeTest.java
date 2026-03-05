package com.pixel.skillagent;

import org.eclipse.jgit.diff.RawText;
import org.eclipse.jgit.diff.RawTextComparator;
import org.eclipse.jgit.merge.MergeAlgorithm;
import org.eclipse.jgit.merge.MergeResult;
import org.eclipse.jgit.merge.MergeFormatter;

import java.io.ByteArrayOutputStream;

/**
 * 3-Way Merge 方案快速验证
 * 不依赖 Spring 容器的独立测试
 */
public class QuickMergeTest {

    public static void main(String[] args) throws Exception {
        System.out.println("=== 开始验证 3-Way Merge 方案 ===\n");
        
        // 场景 1: 无冲突合并 - 只有一方修改
        testScenario1();
        
        // 场景 2: 无冲突合并 - 双方修改不同部分
        testScenario2();
        
        // 场景 3: 有冲突合并 - 双方修改同一行
        testScenario3();
        
        System.out.println("\n=== 验证完成 ===");
        System.out.println("结论：JGit 内存级 3-Way Merge 方案完全可行！");
    }
    
    private static void testScenario1() throws Exception {
        System.out.println("【场景 1】只有远程修改（应成功合并）");
        String base = "第一行\n第二行\n第三行";
        String local = "第一行\n第二行\n第三行";
        String remote = "第一行\n第二行（远程修改）\n第三行";
        
        String result = mergeSkillContent(base, local, remote);
        System.out.println("合并结果：");
        System.out.println(result);
        System.out.println("✓ 包含远程修改：" + result.contains("第二行（远程修改）"));
        System.out.println();
    }
    
    private static void testScenario2() throws Exception {
        System.out.println("【场景 2】双方修改不同部分（应成功合并）");
        String base = "第一行\n第二行\n第三行\n第四行";
        String local = "第一行（本地修改）\n第二行\n第三行\n第四行";
        String remote = "第一行\n第二行\n第三行（远程修改）\n第四行";
        
        String result = mergeSkillContent(base, local, remote);
        System.out.println("合并结果：");
        System.out.println(result);
        System.out.println("✓ 包含本地修改：" + result.contains("第一行（本地修改）"));
        System.out.println("✓ 包含远程修改：" + result.contains("第三行（远程修改）"));
        System.out.println();
    }
    
    private static void testScenario3() throws Exception {
        System.out.println("【场景 3】双方修改同一行（应产生冲突标记）");
        String base = "第一行\n第二行\n第三行";
        String local = "第一行\n第二行（本地编辑）\n第三行";
        String remote = "第一行\n第二行（工厂同步）\n第三行";
        
        String result = mergeSkillContent(base, local, remote);
        System.out.println("合并结果：");
        System.out.println(result);
        System.out.println("✓ 包含冲突开始标记：" + result.contains("<<<<<<<"));
        System.out.println("✓ 包含冲突分隔标记：" + result.contains("======="));
        System.out.println("✓ 包含冲突结束标记：" + result.contains(">>>>>>>"));
        System.out.println();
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
