package com.example.hotel_api.service;

import com.example.hotel_api.dto.*;
import java.util.List;
import java.util.Map;

public interface HotelService {
    List<HotelShortDto> getAllHotels();
    HotelFullDto getHotelById(Long id);
    List<HotelShortDto> searchHotels(String name, String brand,
                                      String city, String country,
                                      List<String> amenities);
    HotelShortDto createHotel(CreateHotelDto dto);
    void addAmenities(Long id, List<String> amenities);
    Map<String, Long> getHistogram(String param);
}