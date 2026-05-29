package com.zhtransport.controller;

import com.zhtransport.entity.Driver;
import com.zhtransport.service.DriverService;
import com.zhtransport.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drivers")
public class DriverController {

    @Autowired
    private DriverService driverService;

    @GetMapping
    public Result<List<Driver>> list() {
        return Result.success(driverService.list());
    }

    @GetMapping("/{id}")
    public Result<Driver> getById(@PathVariable Long id) {
        return Result.success(driverService.getById(id));
    }

    @PostMapping
    public Result<Boolean> save(@RequestBody Driver driver) {
        return Result.success(driverService.save(driver));
    }

    @PutMapping("/{id}")
    public Result<Boolean> update(@PathVariable Long id, @RequestBody Driver driver) {
        driver.setId(id);
        return Result.success(driverService.updateById(driver));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(driverService.removeById(id));
    }
}
