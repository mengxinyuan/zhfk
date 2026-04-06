package com.zhfk.entity;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;

@Data
@TableName("p_invoice")
public class Invoice {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String invoiceNo;
    private String invoiceCode;
    private Date invoiceDate;
    private Double amount;
    private String seller;
    private String buyer;
    private String status;
    private Long attachmentId;
    private Long createUserId;
    private Date createDate;
    private Long updateUserId;
    private Date updateDate;
}