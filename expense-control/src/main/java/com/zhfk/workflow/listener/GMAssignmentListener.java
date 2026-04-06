package com.zhfk.workflow.listener;

import org.springframework.stereotype.Component;

@Component
public class GMAssignmentListener {

    // 暂时移除TaskListener实现
    public void notify(Object delegateTask) {
        // 这里应该根据业务逻辑获取总经理ID
        // 例如：查询总经理职位的用户
        String gmId = "4"; // 示例：假设总经理ID为4
        // delegateTask.setAssignee(gmId);
    }
}
