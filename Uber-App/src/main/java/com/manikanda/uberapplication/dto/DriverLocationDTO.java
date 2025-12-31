package com.manikanda.uberapplication.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DriverLocationDTO {

    private Integer driverId;
    private Double latitude;
    private Double longitude;

}
