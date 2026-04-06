package com.zhfk.mapper;

import com.zhfk.entity.WorkflowNode;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;

public interface WorkflowNodeMapper extends BaseMapper<WorkflowNode> {
    List<WorkflowNode> selectByWorkflowId(Long workflowId);
}
