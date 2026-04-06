package com.zhfk.controller;

import com.zhfk.entity.Attachment;
import com.zhfk.service.AttachmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/attachment")
public class AttachmentController {

    @Autowired
    private AttachmentService attachmentService;

    @PostMapping("/upload")
    public Long upload(@RequestParam MultipartFile file, @RequestParam String moduleType, @RequestParam Long moduleId) {
        String uploadDir = "uploads/";
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        String filePath = uploadDir + fileName;

        try {
            file.transferTo(new File(filePath));

            Attachment attachment = new Attachment();
            attachment.setFileName(file.getOriginalFilename());
            attachment.setFilePath(filePath);
            attachment.setFileSize(file.getSize());
            attachment.setFileType(file.getContentType());
            attachment.setModuleType(moduleType);
            attachment.setModuleId(moduleId);

            attachmentService.saveAttachment(attachment);
            return attachment.getId();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    @GetMapping("/get/{id}")
    public Attachment get(@PathVariable Long id) {
        return attachmentService.getAttachmentById(id);
    }
}