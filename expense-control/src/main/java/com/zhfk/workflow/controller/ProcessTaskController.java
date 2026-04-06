package com.zhfk.workflow.controller;

import com.zhfk.common.Result;
import com.zhfk.workflow.service.TaskService;
import org.flowable.task.api.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/workflow/task")
public class ProcessTaskController {

    @Autowired
    @Qualifier("customTaskService")
    private TaskService taskService;

    @GetMapping("/todo")
    public Result<List<Task>> getTodoList(@RequestParam Long userId) {
        List<Task> tasks = taskService.getTodoList(userId);
        return Result.success(tasks);
    }

    @GetMapping("/done")
    public Result<List<Object>> getDoneList(@RequestParam Long userId) {
        List<Object> tasks = taskService.getDoneList(userId);
        return Result.success(tasks);
    }

    @PostMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable String id, @RequestBody Map<String, Object> variables) {
        taskService.completeTask(id, variables);
        return Result.success();
    }

    @PostMapping("/{id}/approve")
    public Result<Void> approve(@PathVariable String id, @RequestParam String comment) {
        taskService.approve(id, comment);
        return Result.success();
    }

    @PostMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable String id, @RequestParam String comment) {
        taskService.reject(id, comment);
        return Result.success();
    }

    @PostMapping("/{id}/transfer")
    public Result<Void> transfer(@PathVariable String id, @RequestParam Long assigneeId) {
        taskService.transferTask(id, assigneeId);
        return Result.success();
    }

    @PostMapping("/{id}/delegate")
    public Result<Void> delegate(@PathVariable String id, @RequestParam Long assigneeId) {
        taskService.delegateTask(id, assigneeId);
        return Result.success();
    }
}
