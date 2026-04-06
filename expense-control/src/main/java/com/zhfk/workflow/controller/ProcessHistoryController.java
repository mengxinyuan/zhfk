package com.zhfk.workflow.controller;

import com.zhfk.common.Result;
import com.zhfk.workflow.service.ProcessHistoryService;
import com.zhfk.workflow.service.ProcessProgress;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.InputStream;
import java.util.List;

@RestController
@RequestMapping("/api/workflow/history")
public class ProcessHistoryController {

    @Autowired
    private ProcessHistoryService processHistoryService;

    @GetMapping("/{instanceId}")
    public Result<List<Object>> getHistory(@PathVariable String instanceId) {
        List<Object> history = processHistoryService.getApprovalHistory(instanceId);
        return Result.success(history);
    }

    @GetMapping("/{instanceId}/diagram")
    public InputStream getDiagram(@PathVariable String instanceId) {
        return processHistoryService.getProcessDiagram(instanceId);
    }

    @GetMapping("/{instanceId}/progress")
    public Result<ProcessProgress> getProgress(@PathVariable String instanceId) {
        ProcessProgress progress = processHistoryService.getProcessProgress(instanceId);
        return Result.success(progress);
    }
}
