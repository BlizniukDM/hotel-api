package com.example.hotel_api.service;

import com.example.hotel_api.dto.*;
import com.example.hotel_api.entity.Hotel;
import com.example.hotel_api.mapper.HotelMapper;
import com.example.hotel_api.repository.HotelRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HotelServiceImpl implements HotelService {

    private final HotelRepository hotelRepository;
    private final HotelMapper hotelMapper;

    @Override
    public List<HotelShortDto> getAllHotels() {
        return hotelRepository.findAll()
                .stream()
                .map(hotelMapper::toShortDto)
                .collect(Collectors.toList());
    }

    @Override
    public HotelFullDto getHotelById(Long id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() ->
                    new EntityNotFoundException("Hotel not found: " + id));
        return hotelMapper.toFullDto(hotel);
    }

    @Override
    public List<HotelShortDto> searchHotels(String name, String brand,
                                             String city, String country,
                                             List<String> amenities) {
        List<Hotel> hotels = hotelRepository.searchHotels(name, brand, city, country);

        if (amenities != null && !amenities.isEmpty()) {
            hotels = hotels.stream()
                    .filter(h -> h.getAmenities().containsAll(amenities))
                    .collect(Collectors.toList());
        }

        return hotels.stream()
                .map(hotelMapper::toShortDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public HotelShortDto createHotel(CreateHotelDto dto) {
        Hotel hotel = hotelMapper.toEntity(dto);
        Hotel saved = hotelRepository.save(hotel);
        return hotelMapper.toShortDto(saved);
    }

    @Override
    @Transactional
    public void addAmenities(Long id, List<String> amenities) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() ->
                    new EntityNotFoundException("Hotel not found: " + id));
        amenities.forEach(a -> {
            if (!hotel.getAmenities().contains(a)) {
                hotel.getAmenities().add(a);
            }
        });
        hotelRepository.save(hotel);
    }

    @Override
    public Map<String, Long> getHistogram(String param) {
        List<Hotel> hotels = hotelRepository.findAll();

        return switch (param.toLowerCase()) {
            case "brand" -> hotels.stream()
                    .filter(h -> h.getBrand() != null)
                    .collect(Collectors.groupingBy(Hotel::getBrand, Collectors.counting()));
            case "city" -> hotels.stream()
                    .filter(h -> h.getCity() != null)
                    .collect(Collectors.groupingBy(Hotel::getCity, Collectors.counting()));
            case "country" -> hotels.stream()
                    .filter(h -> h.getCountry() != null)
                    .collect(Collectors.groupingBy(Hotel::getCountry, Collectors.counting()));
            case "amenities" -> hotels.stream()
                    .flatMap(h -> h.getAmenities().stream())
                    .collect(Collectors.groupingBy(a -> a, Collectors.counting()));
            default -> throw new IllegalArgumentException("Unknown param: " + param);
        };
    }
}