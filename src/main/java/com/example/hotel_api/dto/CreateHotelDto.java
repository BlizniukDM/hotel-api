package com.example.hotel_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateHotelDto {

    @NotBlank
    private String name;

    private String description;

    private String brand;

    @NotNull
    private HotelFullDto.AddressDto address;

    @NotNull
    private HotelFullDto.ContactsDto contacts;

    private HotelFullDto.ArrivalTimeDto arrivalTime;
}