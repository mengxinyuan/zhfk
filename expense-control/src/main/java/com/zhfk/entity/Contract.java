package com.zhfk.entity;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;

@Data
@TableName("p_contract")
public class Contract {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String contractNo;
    private String name;
    private Double amount;
    private Date startDate;
    private Date endDate;
    private String status;
    private String description;
    private Long attachmentId;
    private Long createUserId;
    private Date createDate;
    private Long updateUserId;
    private Date updateDate;
}