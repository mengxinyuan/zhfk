package com.zhfk.service.impl;

import com.zhfk.entity.Attachment;
import com.zhfk.mapper.AttachmentMapper;
import com.zhfk.service.AttachmentService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import java.util.Date;

@Service
public class AttachmentServiceImpl extends ServiceImpl<AttachmentMapper, Attachment> implements AttachmentService {
    @Override
    public void saveAttachment(Attachment attachment) {
        attachment.setCreateDate(new Date());
        attachment.setUpdateDate(new Date());
        baseMapper.insert(attachment);
    }

    @Override
    public Attachment getAttachmentById(Long id) {
        return baseMapper.selectById(id);
    }
}