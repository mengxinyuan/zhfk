package com.zhfk.controller;

import com.zhfk.entity.Contract;
import com.zhfk.service.ContractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/contract")
public class ContractController {

    @Autowired
    private ContractService contractService;

    @GetMapping("/list")
    public List<Contract> list() {
        return contractService.list();
    }

    @PostMapping("/create")
    public boolean create(@RequestBody Contract contract) {
        return contractService.save(contract);
    }

    @PutMapping("/update")
    public boolean update(@RequestBody Contract contract) {
        return contractService.updateById(contract);
    }

    @DeleteMapping("/delete/{id}")
    public boolean delete(@PathVariable Long id) {
        return contractService.removeById(id);
    }
}