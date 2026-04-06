package com.zhfk.workflow.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("p_process_definition_ext")
public class ProcessDefinitionExt {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String processDefinitionId;
    private String processKey;
    private String processName;
    private String businessType;
    private Integer version;
    private String description;
    private String status;
    private Long createUserId;
    private Date createDate;
    private Long updateUserId;
    private Date updateDate;
}
