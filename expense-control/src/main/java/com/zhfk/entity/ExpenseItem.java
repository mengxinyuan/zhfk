package com.zhfk.entity;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;

@Data
@TableName("p_expense_item")
public class ExpenseItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long claimId;
    private String itemType;
    private Double amount;
    private Date expenseDate;
    private String description;
    private Long attachmentId;
    private String invoiceNo;
    private String invoiceCode;
    private Long createUserId;
    private Date createDate;
    private Long updateUserId;
    private Date updateDate;
}