package com.manikanda.uberapplication.service;

import java.util.List;

import com.manikanda.uberapplication.dto.DriverLocationDTO;

public interface LocationService {

    Boolean saveDriverLocation(Integer driverId, Double latitude, Double longitude);

    List<DriverLocationDTO> getNearByDrivers(Double latitude, Double longitude, Double radius);

}
