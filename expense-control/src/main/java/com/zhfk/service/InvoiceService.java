package com.zhfk.service;

import com.zhfk.entity.Invoice;
import com.baomidou.mybatisplus.extension.service.IService;

public interface InvoiceService extends IService<Invoice> {
    void saveInvoice(Invoice invoice);
    void updateInvoiceStatus(Long id, String status);
}