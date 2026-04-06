package com.zhfk.workflow.service.impl;

import com.zhfk.workflow.service.TaskService;
import org.flowable.engine.HistoryService;
import org.flowable.task.api.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service("customTaskService")
public class TaskServiceImpl implements TaskService {

    @Autowired
    private HistoryService historyService;

    @Override
    public List<Task> getTodoList(Long userId) {
        // 暂时返回空列表
        return new ArrayList<>();
    }

    @Override
    public List<Object> getDoneList(Long userId) {
        // 暂时返回空列表
        return new ArrayList<>();
    }

    @Override
    public void completeTask(String taskId, Map<String, Object> variables) {
        // 暂时空实现
    }

    @Override
    public void approve(String taskId, String comment) {
        // 暂时空实现
    }

    @Override
    public void reject(String taskId, String comment) {
        // 暂时空实现
    }

    @Override
    public void transferTask(String taskId, Long assigneeId) {
        // 暂时空实现
    }

    @Override
    public void delegateTask(String taskId, Long assigneeId) {
        // 暂时空实现
    }
}
