package com.zhfk.controller;

import com.zhfk.entity.Workflow;
import com.zhfk.entity.WorkflowNode;
import com.zhfk.service.WorkflowService;
import com.zhfk.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/workflow")
public class WorkflowController {

    @Autowired
    private WorkflowService workflowService;

    @GetMapping("/list")
    public Result<List<Workflow>> list(@RequestParam(required = false) String workflowName, @RequestParam(required = false) String workflowCode) {
        return Result.success(workflowService.listWorkflows(workflowName, workflowCode));
    }

    @GetMapping("/get/{id}")
    public Result<Workflow> get(@PathVariable Long id) {
        return Result.success(workflowService.getWorkflowById(id));
    }

    @GetMapping("/nodes/{workflowId}")
    public Result<List<WorkflowNode>> getNodes(@PathVariable Long workflowId) {
        return Result.success(workflowService.getNodesByWorkflowId(workflowId));
    }

    @PostMapping("/save")
    public Result<Boolean> save(@RequestBody WorkflowRequest request) {
        return Result.success(workflowService.saveWorkflow(request.getWorkflow(), request.getNodes()));
    }

    @PostMapping("/update")
    public Result<Boolean> update(@RequestBody WorkflowRequest request) {
        return Result.success(workflowService.updateWorkflow(request.getWorkflow(), request.getNodes()));
    }

    @DeleteMapping("/delete/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(workflowService.deleteWorkflow(id));
    }

    // 请求体包装类
    public static class WorkflowRequest {
        private Workflow workflow;
        private List<WorkflowNode> nodes;

        public Workflow getWorkflow() {
            return workflow;
        }

        public void setWorkflow(Workflow workflow) {
            this.workflow = workflow;
        }

        public List<WorkflowNode> getNodes() {
            return nodes;
        }

        public void setNodes(List<WorkflowNode> nodes) {
            this.nodes = nodes;
        }
    }
}
