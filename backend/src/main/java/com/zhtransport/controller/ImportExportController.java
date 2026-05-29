package com.zhtransport.controller;

import com.zhtransport.service.ExcelService;
import com.zhtransport.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class ImportExportController {

    @Autowired
    private ExcelService excelService;

    @PostMapping("/import/excel")
    public Result<Integer> importExcel(@RequestParam("file") MultipartFile file) {
        try {
            int count = excelService.importDetails(file);
            return Result.success(count);
        } catch (Exception e) {
            return Result.error("导入失败: " + e.getMessage());
        }
    }
}
