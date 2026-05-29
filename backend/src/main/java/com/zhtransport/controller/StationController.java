package com.zhtransport.controller;

import com.zhtransport.entity.Station;
import com.zhtransport.service.StationService;
import com.zhtransport.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stations")
public class StationController {

    @Autowired
    private StationService stationService;

    @GetMapping
    public Result<List<Station>> list() {
        return Result.success(stationService.list());
    }

    @GetMapping("/{id}")
    public Result<Station> getById(@PathVariable Long id) {
        return Result.success(stationService.getById(id));
    }

    @PostMapping
    public Result<Boolean> save(@RequestBody Station station) {
        return Result.success(stationService.save(station));
    }

    @PutMapping("/{id}")
    public Result<Boolean> update(@PathVariable Long id, @RequestBody Station station) {
        station.setId(id);
        return Result.success(stationService.updateById(station));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(stationService.removeById(id));
    }
}
