package com.zhfk.controller;

import com.zhfk.common.Result;
import com.zhfk.entity.Invoice;
import com.zhfk.service.InvoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/invoice")
public class InvoiceController {

    @Autowired
    private InvoiceService invoiceService;

    @GetMapping("/list")
    public Result<List<Invoice>> list() {
        return Result.success(invoiceService.list());
    }

    @PostMapping("/create")
    public Result<Boolean> create(@RequestBody Invoice invoice) {
        try {
            invoiceService.saveInvoice(invoice);
            return Result.success(true);
        } catch (Exception e) {
            return Result.error("创建失败：" + e.getMessage());
        }
    }

    @PutMapping("/update")
    public Result<Boolean> update(@RequestBody Invoice invoice) {
        return Result.success(invoiceService.updateById(invoice));
    }

    @PutMapping("/updateStatus")
    public Result<Boolean> updateStatus(@RequestParam Long id, @RequestParam String status) {
        try {
            invoiceService.updateInvoiceStatus(id, status);
            return Result.success(true);
        } catch (Exception e) {
            return Result.error("更新状态失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(invoiceService.removeById(id));
    }
}
