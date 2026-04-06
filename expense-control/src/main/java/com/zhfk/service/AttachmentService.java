package com.zhfk.service;

import com.zhfk.entity.Attachment;
import com.baomidou.mybatisplus.extension.service.IService;

public interface AttachmentService extends IService<Attachment> {
    void saveAttachment(Attachment attachment);
    Attachment getAttachmentById(Long id);
}