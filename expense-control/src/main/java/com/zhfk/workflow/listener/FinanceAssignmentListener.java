package com.zhfk.workflow.listener;

import org.springframework.stereotype.Component;

@Component
public class FinanceAssignmentListener {

    // 暂时移除TaskListener实现
    public void notify(Object delegateTask) {
        // 这里应该根据业务逻辑获取财务审批人ID
        // 例如：查询财务部门的审批人
        String financeId = "3"; // 示例：假设财务审批人ID为3
        // delegateTask.setAssignee(financeId);
    }
}
