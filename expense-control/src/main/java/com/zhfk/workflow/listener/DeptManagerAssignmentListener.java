package com.zhfk.workflow.listener;

import org.springframework.stereotype.Component;

@Component
public class DeptManagerAssignmentListener {

    // 暂时移除TaskListener实现
    public void notify(Object delegateTask) {
        // 这里应该根据业务逻辑获取部门经理ID
        // 例如：从流程变量中获取发起人部门ID，然后查询部门经理
        String deptManagerId = "2"; // 示例：假设部门经理ID为2
        // delegateTask.setAssignee(deptManagerId);
    }
}
