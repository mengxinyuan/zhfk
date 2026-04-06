package com.zhfk.controller;

import com.zhfk.common.Result;
import com.zhfk.entity.ExpenseClaim;
import com.zhfk.service.ExpenseClaimService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/expense")
public class ExpenseClaimController {

    @Autowired
    private ExpenseClaimService expenseClaimService;

    @PostMapping("/submit")
    public Result<Boolean> submit(@RequestBody ExpenseClaim claim) {
        try {
            expenseClaimService.submitClaim(claim);
            return Result.success(true);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            return Result.error("提交失败：" + e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result<List<ExpenseClaim>> list() {
        return Result.success(expenseClaimService.list());
    }

    @GetMapping("/list/{userId}")
    public Result<List<ExpenseClaim>> listByUser(@PathVariable Long userId) {
        QueryWrapper<ExpenseClaim> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        return Result.success(expenseClaimService.list(wrapper));
    }

    @GetMapping("/listByDepartment")
    public Result<List<ExpenseClaim>> listByDepartment(@RequestParam Long departmentId) {
        return Result.success(expenseClaimService.listByDepartment(departmentId));
    }

    @PostMapping("/approve")
    public Result<Boolean> approve(@RequestParam Long claimId, @RequestParam Long approverId, @RequestParam String status, @RequestParam String comment) {
        try {
            expenseClaimService.approveClaim(claimId, approverId, status, comment);
            return Result.success(true);
        } catch (Exception e) {
            return Result.error("审批失败：" + e.getMessage());
        }
    }

    @PutMapping("/update")
    public Result<Boolean> update(@RequestBody ExpenseClaim claim) {
        return Result.success(expenseClaimService.updateById(claim));
    }

    @DeleteMapping("/delete/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(expenseClaimService.removeById(id));
    }
}
