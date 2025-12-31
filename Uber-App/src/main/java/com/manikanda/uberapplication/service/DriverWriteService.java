package com.manikanda.uberapplication.service;

import com.manikanda.uberapplication.dto.DriverRequest;
import com.manikanda.uberapplication.dto.DriverResponse;

public interface DriverWriteService {
    DriverResponse create(DriverRequest request);
    DriverResponse update(Long id, DriverRequest request);
    void delete(Long id);
}
