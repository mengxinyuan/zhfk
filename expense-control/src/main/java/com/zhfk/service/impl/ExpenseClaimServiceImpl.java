package com.zhfk.service.impl;

import com.zhfk.entity.ExpenseClaim;
import com.zhfk.entity.ApprovalProcess;
import com.zhfk.mapper.ExpenseClaimMapper;
import com.zhfk.mapper.ApprovalProcessMapper;
import com.zhfk.service.ExpenseClaimService;
import com.zhfk.utils.SecurityUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;

@Service
public class ExpenseClaimServiceImpl extends ServiceImpl<ExpenseClaimMapper, ExpenseClaim> implements ExpenseClaimService {

    @Autowired
    private ApprovalProcessMapper approvalProcessMapper;

    @Override
    @Transactional
    public void submitClaim(ExpenseClaim claim) {
        // 从SecurityContext获取当前登录用户ID
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new IllegalArgumentException("用户未登录或登录已过期");
        }
        // 设置用户ID为当前登录用户
        claim.setUserId(currentUserId);

        // 参数校验
        if (claim.getClaimNo() == null || claim.getClaimNo().trim().isEmpty()) {
            throw new IllegalArgumentException("报销单号不能为空");
        }
        if (claim.getAmount() == null || claim.getAmount() <= 0) {
            throw new IllegalArgumentException("报销金额必须大于0");
        }

        claim.setSubmitDate(new Date());
        claim.setStatus("PENDING");
        claim.setCreateDate(new Date());
        claim.setUpdateDate(new Date());
        baseMapper.insert(claim);

        // 创建审批流程记录
        ApprovalProcess process = new ApprovalProcess();
        process.setClaimId(claim.getId());
        process.setApproverId(claim.getUserId()); // 设置审批人ID为申请人ID（待审批状态）
        process.setStatus("PENDING");
        process.setProcessDate(new Date());
        process.setStep(1);
        process.setCreateDate(new Date());
        process.setUpdateDate(new Date());
        approvalProcessMapper.insert(process);
    }

    @Override
    @Transactional
    public void approveClaim(Long claimId, Long approverId, String status, String comment) {
        ExpenseClaim claim = baseMapper.selectById(claimId);
        if (claim != null) {
            claim.setStatus(status);
            claim.setApproveDate(new Date());
            claim.setApproverId(approverId);
            claim.setUpdateDate(new Date());
            baseMapper.updateById(claim);

            // 更新审批流程记录
            QueryWrapper<ApprovalProcess> wrapper = new QueryWrapper<>();
            wrapper.eq("claim_id", claimId).orderByDesc("step").last("limit 1");
            ApprovalProcess process = approvalProcessMapper.selectOne(wrapper);
            if (process != null) {
                process.setStatus(status);
                process.setApproverId(approverId);
                process.setComment(comment);
                process.setProcessDate(new Date());
                process.setUpdateDate(new Date());
                approvalProcessMapper.updateById(process);
            }
        }
    }

    @Override
    public List<ExpenseClaim> listByDepartment(Long departmentId) {
        // 这里需要根据部门ID查询报销单
        // 由于 ExpenseClaim 表中没有直接的 departmentId 字段，需要通过用户表关联查询
        // 这里简化实现，直接返回所有报销单
        // 实际项目中需要实现多表关联查询
        return baseMapper.selectList(null);
    }
}
