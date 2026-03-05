package com.pixel.skillagent.service;

import org.eclipse.jgit.diff.RawText;
import org.eclipse.jgit.diff.RawTextComparator;
import org.eclipse.jgit.merge.MergeAlgorithm;
import org.eclipse.jgit.merge.MergeResult;
import org.eclipse.jgit.merge.MergeFormatter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;

/**
 * 内存级 3-Way Merge 服务
 * 使用 JGit 的合并算法在内存中完成三方合并，不涉及任何磁盘 IO
 */
@Service
public class SkillContentMergeService {

    /**
     * 执行三方合并
     * 
     * @param base   基础版本：上一次 mcpfactory 同步过来且被接受的版本内容
     * @param local  本地版本：当前 aiopmng 数据库中最新的内容（包含本地编辑）
     * @param remote 远程版本：刚刚通过 MQ 从 mcpfactory 收到的最新变更内容
     * @return 合并后的内容，如果有冲突会插入 Git 风格的冲突标记
     * @throws Exception 合并过程中的异常
     */
    public String mergeSkillContent(String base, String local, String remote) throws Exception {
        // 将字符串转换为 RawText 对象供 JGit 使用
        RawText baseText = new RawText(base.getBytes("UTF-8"));
        RawText localText = new RawText(local.getBytes("UTF-8"));
        RawText remoteText = new RawText(remote.getBytes("UTF-8"));

        // 创建合并算法实例
        MergeAlgorithm mergeAlg = new MergeAlgorithm();
        
        // 执行三方合并
        MergeResult<RawText> result = mergeAlg.merge(
            RawTextComparator.DEFAULT, 
            baseText, 
            localText, 
            remoteText
        );

        // 格式化合并结果
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        MergeFormatter formatter = new MergeFormatter();
        
        // 格式化输出，自动插入冲突标记（如果有冲突）
        formatter.formatMerge(
            out, 
            result, 
            "Base",                    // Base 版本标签
            "aiopmng (Local)",         // Local 版本标签
            "mcpfactory (Remote)",     // Remote 版本标签
            "UTF-8"
        );
        
        return out.toString("UTF-8");
    }
}
