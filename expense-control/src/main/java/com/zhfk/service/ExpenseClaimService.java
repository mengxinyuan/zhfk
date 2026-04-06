package com.zhfk.service;

import com.zhfk.entity.ExpenseClaim;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ExpenseClaimService extends IService<ExpenseClaim> {
    void submitClaim(ExpenseClaim claim);
    void approveClaim(Long claimId, Long approverId, String status, String comment);
    java.util.List<ExpenseClaim> listByDepartment(Long departmentId);
}
