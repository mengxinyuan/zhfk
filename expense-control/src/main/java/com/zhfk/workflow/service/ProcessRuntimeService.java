package com.zhfk.workflow.service;

import org.flowable.engine.runtime.ProcessInstance;

import java.util.Map;

public interface ProcessRuntimeService {
    // 启动流程实例
    ProcessInstance startProcessInstance(String processKey, String businessKey, 
                                         Map<String, Object> variables);
    
    // 获取流程实例
    ProcessInstance getProcessInstance(String processInstanceId);
    
    // 终止流程实例
    void terminateProcessInstance(String processInstanceId, String reason);
    
    // 删除流程实例
    void deleteProcessInstance(String processInstanceId, String reason);
}
