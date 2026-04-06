package com.zhfk.service.impl;

import com.zhfk.entity.Workflow;
import com.zhfk.entity.WorkflowNode;
import com.zhfk.mapper.WorkflowMapper;
import com.zhfk.mapper.WorkflowNodeMapper;
import com.zhfk.service.WorkflowService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;

@Service
public class WorkflowServiceImpl extends ServiceImpl<WorkflowMapper, Workflow> implements WorkflowService {

    @Autowired
    private WorkflowNodeMapper workflowNodeMapper;

    @Override
    public List<Workflow> listWorkflows() {
        return baseMapper.selectList(null);
    }

    @Override
    public List<Workflow> listWorkflows(String workflowName, String workflowCode) {
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Workflow> wrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        if (workflowName != null && !workflowName.isEmpty()) {
            wrapper.like("workflow_name", workflowName);
        }
        if (workflowCode != null && !workflowCode.isEmpty()) {
            wrapper.like("workflow_code", workflowCode);
        }
        return baseMapper.selectList(wrapper);
    }

    @Override
    public Workflow getWorkflowById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    @Transactional
    public boolean saveWorkflow(Workflow workflow, List<WorkflowNode> nodes) {
        // 保存工作流
        workflow.setCreateDate(new Date());
        workflow.setUpdateDate(new Date());
        boolean saved = baseMapper.insert(workflow) > 0;
        
        // 保存工作流节点
        if (saved && nodes != null && !nodes.isEmpty()) {
            for (WorkflowNode node : nodes) {
                node.setWorkflowId(workflow.getId());
                node.setCreateDate(new Date());
                node.setUpdateDate(new Date());
                workflowNodeMapper.insert(node);
            }
        }
        return saved;
    }

    @Override
    @Transactional
    public boolean updateWorkflow(Workflow workflow, List<WorkflowNode> nodes) {
        // 更新工作流
        workflow.setUpdateDate(new Date());
        boolean updated = baseMapper.updateById(workflow) > 0;
        
        // 删除旧节点
        if (updated) {
            workflowNodeMapper.delete(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<WorkflowNode>()
                    .eq("workflow_id", workflow.getId()));
            
            // 保存新节点
            if (nodes != null && !nodes.isEmpty()) {
                for (WorkflowNode node : nodes) {
                    node.setWorkflowId(workflow.getId());
                    node.setCreateDate(new Date());
                    node.setUpdateDate(new Date());
                    workflowNodeMapper.insert(node);
                }
            }
        }
        return updated;
    }

    @Override
    @Transactional
    public boolean deleteWorkflow(Long id) {
        // 删除工作流节点
        workflowNodeMapper.delete(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<WorkflowNode>()
                .eq("workflow_id", id));
        
        // 删除工作流
        return baseMapper.deleteById(id) > 0;
    }

    @Override
    public List<WorkflowNode> getNodesByWorkflowId(Long workflowId) {
        return workflowNodeMapper.selectByWorkflowId(workflowId);
    }
}
