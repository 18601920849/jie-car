package com.zhtransport.controller;

import com.zhtransport.entity.LicensePlate;
import com.zhtransport.service.LicensePlateService;
import com.zhtransport.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/plates")
public class LicensePlateController {

    @Autowired
    private LicensePlateService licensePlateService;

    @GetMapping
    public Result<List<LicensePlate>> list() {
        return Result.success(licensePlateService.list());
    }

    @GetMapping("/{id}")
    public Result<LicensePlate> getById(@PathVariable Long id) {
        return Result.success(licensePlateService.getById(id));
    }

    @PostMapping
    public Result<Boolean> save(@RequestBody LicensePlate plate) {
        return Result.success(licensePlateService.save(plate));
    }

    @PutMapping("/{id}")
    public Result<Boolean> update(@PathVariable Long id, @RequestBody LicensePlate plate) {
        plate.setId(id);
        return Result.success(licensePlateService.updateById(plate));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(licensePlateService.removeById(id));
    }
}
