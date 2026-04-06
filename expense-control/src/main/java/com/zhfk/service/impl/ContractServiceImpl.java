package com.zhfk.service.impl;

import com.zhfk.entity.Contract;
import com.zhfk.mapper.ContractMapper;
import com.zhfk.service.ContractService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class ContractServiceImpl extends ServiceImpl<ContractMapper, Contract> implements ContractService {
}