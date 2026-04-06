package com.zhfk.workflow.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("p_process_instance_ext")
public class ProcessInstanceExt {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String processInstanceId;
    private String businessKey;
    private String businessType;
    private Long startUserId;
    private String status;
    private Date createDate;
    private Date updateDate;
}
