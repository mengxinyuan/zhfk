package com.zhfk.workflow.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("p_task_ext")
public class TaskExt {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String taskId;
    private String processInstanceId;
    private String businessKey;
    private String businessType;
    private String taskName;
    private Long assigneeId;
    private String assigneeName;
    private Long ownerId;
    private Integer priority;
    private Date dueDate;
    private Date createDate;
    private Date updateDate;
}
