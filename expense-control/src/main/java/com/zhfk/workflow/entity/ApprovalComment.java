package com.zhfk.workflow.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("p_approval_comment")
public class ApprovalComment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String taskId;
    private String processInstanceId;
    private String businessKey;
    private Long approverId;
    private String approverName;
    private String action; // APPROVE, REJECT, TRANSFER
    private String comment;
    private String attachmentIds;
    private Date createDate;
}
