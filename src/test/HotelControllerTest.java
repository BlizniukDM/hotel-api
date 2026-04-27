package com.example.hotel_api;

import com.example.hotel_api.dto.CreateHotelDto;
import com.example.hotel_api.dto.HotelFullDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class HotelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private CreateHotelDto createTestHotelDto() {
        CreateHotelDto dto = new CreateHotelDto();
        dto.setName("Test Hotel");
        dto.setDescription("Test Description");
        dto.setBrand("TestBrand");

        HotelFullDto.AddressDto address = new HotelFullDto.AddressDto();
        address.setHouseNumber(1);
        address.setStreet("Test Street");
        address.setCity("TestCity");
        address.setCountry("TestCountry");
        address.setPostCode("000000");
        dto.setAddress(address);

        HotelFullDto.ContactsDto contacts = new HotelFullDto.ContactsDto();
        contacts.setPhone("+1 234 567-89-00");
        contacts.setEmail("test@test.com");
        dto.setContacts(contacts);

        HotelFullDto.ArrivalTimeDto arrivalTime = new HotelFullDto.ArrivalTimeDto();
        arrivalTime.setCheckIn("14:00");
        arrivalTime.setCheckOut("12:00");
        dto.setArrivalTime(arrivalTime);

        return dto;
    }

    @Test
    void getAllHotels_shouldReturnList() throws Exception {
        mockMvc.perform(get("/property-view/hotels"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void createHotel_shouldReturnCreated() throws Exception {
        mockMvc.perform(post("/property-view/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createTestHotelDto())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Test Hotel"))
                .andExpect(jsonPath("$.phone").value("+1 234 567-89-00"));
    }

    @Test
    void getHotelById_shouldReturnHotel() throws Exception {
        String response = mockMvc.perform(post("/property-view/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createTestHotelDto())))
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(response).get("id").asLong();

        mockMvc.perform(get("/property-view/hotels/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Hotel"))
                .andExpect(jsonPath("$.brand").value("TestBrand"));
    }

    @Test
    void getHotelById_notFound_shouldReturn404() throws Exception {
        mockMvc.perform(get("/property-view/hotels/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchHotels_byCity_shouldReturnResults() throws Exception {
        mockMvc.perform(post("/property-view/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createTestHotelDto())))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/property-view/search?city=TestCity"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Test Hotel"));
    }

    @Test
    void addAmenities_shouldReturn200() throws Exception {
        String response = mockMvc.perform(post("/property-view/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createTestHotelDto())))
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(response).get("id").asLong();

        List<String> amenities = List.of("Free WiFi", "Fitness center");

        mockMvc.perform(post("/property-view/hotels/" + id + "/amenities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(amenities)))
                .andExpect(status().isOk());
    }

    @Test
    void getHistogram_byCity_shouldReturnMap() throws Exception {
        mockMvc.perform(post("/property-view/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createTestHotelDto())))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/property-view/histogram/city"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.TestCity").value(1));
    }
}