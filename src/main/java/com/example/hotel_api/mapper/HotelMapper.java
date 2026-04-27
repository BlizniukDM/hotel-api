package com.example.hotel_api.mapper;

import com.example.hotel_api.dto.*;
import com.example.hotel_api.entity.Hotel;
import org.springframework.stereotype.Component;

@Component
public class HotelMapper {

    public HotelShortDto toShortDto(Hotel hotel) {
        String address = String.format("%d %s, %s, %s, %s",
                hotel.getHouseNumber(),
                hotel.getStreet(),
                hotel.getCity(),
                hotel.getPostCode(),
                hotel.getCountry());

        return HotelShortDto.builder()
                .id(hotel.getId())
                .name(hotel.getName())
                .description(hotel.getDescription())
                .address(address)
                .phone(hotel.getPhone())
                .build();
    }

    public HotelFullDto toFullDto(Hotel hotel) {
        return HotelFullDto.builder()
                .id(hotel.getId())
                .name(hotel.getName())
                .description(hotel.getDescription())
                .brand(hotel.getBrand())
                .address(HotelFullDto.AddressDto.builder()
                        .houseNumber(hotel.getHouseNumber())
                        .street(hotel.getStreet())
                        .city(hotel.getCity())
                        .country(hotel.getCountry())
                        .postCode(hotel.getPostCode())
                        .build())
                .contacts(HotelFullDto.ContactsDto.builder()
                        .phone(hotel.getPhone())
                        .email(hotel.getEmail())
                        .build())
                .arrivalTime(HotelFullDto.ArrivalTimeDto.builder()
                        .checkIn(hotel.getCheckIn())
                        .checkOut(hotel.getCheckOut())
                        .build())
                .amenities(hotel.getAmenities())
                .build();
    }

    public Hotel toEntity(CreateHotelDto dto) {
        Hotel hotel = new Hotel();
        hotel.setName(dto.getName());
        hotel.setDescription(dto.getDescription());
        hotel.setBrand(dto.getBrand());

        if (dto.getAddress() != null) {
            hotel.setHouseNumber(dto.getAddress().getHouseNumber());
            hotel.setStreet(dto.getAddress().getStreet());
            hotel.setCity(dto.getAddress().getCity());
            hotel.setCountry(dto.getAddress().getCountry());
            hotel.setPostCode(dto.getAddress().getPostCode());
        }
        if (dto.getContacts() != null) {
            hotel.setPhone(dto.getContacts().getPhone());
            hotel.setEmail(dto.getContacts().getEmail());
        }
        if (dto.getArrivalTime() != null) {
            hotel.setCheckIn(dto.getArrivalTime().getCheckIn());
            hotel.setCheckOut(dto.getArrivalTime().getCheckOut());
        }
        return hotel;
    }
}