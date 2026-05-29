package com.zhtransport.service;

import org.springframework.web.multipart.MultipartFile;

public interface ExcelService {

    int importDetails(MultipartFile file) throws Exception;
}
