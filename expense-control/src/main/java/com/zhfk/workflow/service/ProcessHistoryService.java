package com.zhfk.workflow.service;

import java.io.InputStream;
import java.util.List;

public interface ProcessHistoryService {
    // 获取审批历史
    List<Object> getApprovalHistory(String processInstanceId);
    
    // 获取流程图（带高亮）
    InputStream getProcessDiagram(String processInstanceId);
    
    // 获取流程进度
    ProcessProgress getProcessProgress(String processInstanceId);
}
