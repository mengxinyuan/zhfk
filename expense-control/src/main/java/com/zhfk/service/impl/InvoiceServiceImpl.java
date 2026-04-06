package com.zhfk.service.impl;

import com.zhfk.entity.Invoice;
import com.zhfk.mapper.InvoiceMapper;
import com.zhfk.service.InvoiceService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import java.util.Date;

@Service
public class InvoiceServiceImpl extends ServiceImpl<InvoiceMapper, Invoice> implements InvoiceService {
    @Override
    public void saveInvoice(Invoice invoice) {
        invoice.setCreateDate(new Date());
        invoice.setUpdateDate(new Date());
        baseMapper.insert(invoice);
    }

    @Override
    public void updateInvoiceStatus(Long id, String status) {
        Invoice invoice = baseMapper.selectById(id);
        if (invoice != null) {
            invoice.setStatus(status);
            invoice.setUpdateDate(new Date());
            baseMapper.updateById(invoice);
        }
    }
}