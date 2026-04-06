package com.zhfk.workflow.service;

import org.flowable.task.api.Task;

import java.util.List;
import java.util.Map;

public interface TaskService {
    // 获取待办任务列表
    List<Task> getTodoList(Long userId);
    
    // 获取已办任务列表
    List<Object> getDoneList(Long userId);
    
    // 完成任务
    void completeTask(String taskId, Map<String, Object> variables);
    
    // 审批通过
    void approve(String taskId, String comment);
    
    // 审批驳回
    void reject(String taskId, String comment);
    
    // 转办任务
    void transferTask(String taskId, Long assigneeId);
    
    // 委托任务
    void delegateTask(String taskId, Long assigneeId);
}
