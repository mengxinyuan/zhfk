package com.zhfk.service.impl;

import com.zhfk.entity.ExpenseItem;
import com.zhfk.mapper.ExpenseItemMapper;
import com.zhfk.service.ExpenseItemService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class ExpenseItemServiceImpl extends ServiceImpl<ExpenseItemMapper, ExpenseItem> implements ExpenseItemService {
}