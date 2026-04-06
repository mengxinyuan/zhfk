package com.zhfk.service;

import com.zhfk.entity.Workflow;
import com.zhfk.entity.WorkflowNode;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

public interface WorkflowService extends IService<Workflow> {
    List<Workflow> listWorkflows();
    List<Workflow> listWorkflows(String workflowName, String workflowCode);
    Workflow getWorkflowById(Long id);
    boolean saveWorkflow(Workflow workflow, List<WorkflowNode> nodes);
    boolean updateWorkflow(Workflow workflow, List<WorkflowNode> nodes);
    boolean deleteWorkflow(Long id);
    List<WorkflowNode> getNodesByWorkflowId(Long workflowId);
}
