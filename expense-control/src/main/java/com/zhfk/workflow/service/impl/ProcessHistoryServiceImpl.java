package com.zhfk.workflow.service.impl;

import com.zhfk.workflow.service.ProcessHistoryService;
import com.zhfk.workflow.service.ProcessProgress;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProcessHistoryServiceImpl implements ProcessHistoryService {

    @Override
    public List<Object> getApprovalHistory(String processInstanceId) {
        // 暂时返回空列表
        return new ArrayList<>();
    }

    @Override
    public InputStream getProcessDiagram(String processInstanceId) {
        // 暂时返回null
        return null;
    }

    @Override
    public ProcessProgress getProcessProgress(String processInstanceId) {
        // 暂时返回一个空的ProcessProgress对象
        ProcessProgress progress = new ProcessProgress();
        // 暂时不设置任何属性
        return progress;
    }
}
