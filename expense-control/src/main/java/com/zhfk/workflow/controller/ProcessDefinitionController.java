package com.zhfk.workflow.controller;

import com.zhfk.common.Result;
import com.zhfk.workflow.service.ProcessDefinitionService;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.ProcessDefinition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workflow/process")
public class ProcessDefinitionController {

    @Autowired
    private ProcessDefinitionService processDefinitionService;

    @PostMapping("/deploy")
    public Result<Deployment> deploy(@RequestParam String processName, @RequestParam String bpmnXml) {
        Deployment deployment = processDefinitionService.deployProcess(processName, bpmnXml);
        return Result.success(deployment);
    }

    @GetMapping("/list")
    public Result<List<ProcessDefinition>> list() {
        List<ProcessDefinition> processDefinitions = processDefinitionService.listProcessDefinitions();
        return Result.success(processDefinitions);
    }

    @GetMapping("/{id}/xml")
    public Result<String> getXml(@PathVariable String id) {
        String xml = processDefinitionService.getProcessDefinitionXml(id);
        return Result.success(xml);
    }

    @PutMapping("/{id}/activate")
    public Result<Void> activate(@PathVariable String id) {
        processDefinitionService.activateProcessDefinition(id);
        return Result.success();
    }

    @PutMapping("/{id}/suspend")
    public Result<Void> suspend(@PathVariable String id) {
        processDefinitionService.suspendProcessDefinition(id);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        processDefinitionService.deleteProcessDefinition(id);
        return Result.success();
    }
}
