package com.zhfk.workflow.service;

import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.ProcessDefinition;

import java.util.List;

public interface ProcessDefinitionService {
    // 部署流程定义
    Deployment deployProcess(String processName, String bpmnXml);
    
    // 获取流程定义列表
    List<ProcessDefinition> listProcessDefinitions();
    
    // 获取流程定义XML
    String getProcessDefinitionXml(String processDefinitionId);
    
    // 激活/挂起流程定义
    void activateProcessDefinition(String processDefinitionId);
    void suspendProcessDefinition(String processDefinitionId);
    
    // 删除流程定义
    void deleteProcessDefinition(String processDefinitionId);
}
