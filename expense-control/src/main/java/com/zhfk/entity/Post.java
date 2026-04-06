package com.zhfk.entity;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;

@Data
@TableName("p_post")
public class Post {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String postCode;
    private String postName;
    private String description;
    private String status;
    private Long createUserId;
    private Date createDate;
    private Long updateUserId;
    private Date updateDate;
}
