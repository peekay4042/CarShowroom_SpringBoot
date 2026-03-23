import com.example.carshowroomapi.CarShowroomApiApplication;
import com.example.carshowroomapi.dto.CarShowroomDto;
import com.example.carshowroomapi.dto.RatingDto;
import com.example.carshowroomapi.dto.VehicleDto;
import com.example.carshowroomapi.model.ItemCondition;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest(classes = CarShowroomApiApplication.class)
@AutoConfigureMockMvc
public class CarShowroomApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testCreateAndGetCarShowroom() throws Exception {
        // Utwórz salon
        CarShowroomDto showroomDto = new CarShowroomDto();
        showroomDto.setNazwa("Test Salon");
        showroomDto.setMaxPojemnosc(10);

        MvcResult result = mockMvc.perform(post("/api/carshowroom")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(showroomDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nazwa", is("Test Salon")))
                .andExpect(jsonPath("$.maxPojemnosc", is(10)))
                .andReturn();

        CarShowroomDto createdShowroom = objectMapper.readValue(
                result.getResponse().getContentAsString(), CarShowroomDto.class);
        assertNotNull(createdShowroom.getId());

        // Pobierz wszystkie salony
        mockMvc.perform(get("/api/carshowrooms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].nazwa", is("Test Salon")));

        // Sprawdź zapełnienie salonu
        mockMvc.perform(get("/api/carshowrooms/" + createdShowroom.getId() + "/fill"))
                .andExpect(status().isOk())
                .andExpect(content().string("0.0"));
    }

    @Test
    public void testAddVehicleToShowroom() throws Exception {
        // Utwórz salon
        CarShowroomDto showroomDto = new CarShowroomDto();
        showroomDto.setNazwa("Vehicle Test Salon");
        showroomDto.setMaxPojemnosc(5);

        MvcResult result = mockMvc.perform(post("/api/carshowroom")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(showroomDto)))
                .andExpect(status().isCreated())
                .andReturn();

        CarShowroomDto createdShowroom = objectMapper.readValue(
                result.getResponse().getContentAsString(), CarShowroomDto.class);

        // Dodaj pojazd do salonu
        VehicleDto vehicleDto = new VehicleDto();
        vehicleDto.setMarka("Toyota");
        vehicleDto.setModel("Corolla");
        vehicleDto.setStan(ItemCondition.NEW);
        vehicleDto.setCena(100000);
        vehicleDto.setPrzebieg(0);
        vehicleDto.setRokProdukcji(2023);
        vehicleDto.setPojemnoscSilnika(1.8);
        vehicleDto.setShowroomId(createdShowroom.getId());

        mockMvc.perform(post("/api/vehicle")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vehicleDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.marka", is("Toyota")))
                .andExpect(jsonPath("$.model", is("Corolla")));

        // Pobierz pojazdy z salonu
        mockMvc.perform(get("/api/carshowroom/" + createdShowroom.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].marka", is("Toyota")));

        /*
        // Pobierz pojazdy jako CSV
        mockMvc.perform(get("/api/carshowroom/" + createdShowroom.getId() + "/csv"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.TEXT_PLAIN));

        // Sprawdź nowe zapełnienie salonu
        mockMvc.perform(get("/api/carshowrooms/" + createdShowroom.getId() + "/fill"))
                .andExpect(status().isOk())
                .andExpect(content().string("20.0"));  // 1/5 = 20%

         */
    }

    /*
    @Test
    public void testAddRatingToShowroom() throws Exception {
        // Utwórz salon
        CarShowroomDto showroomDto = new CarShowroomDto();
        showroomDto.setNazwa("Rating Test Salon");
        showroomDto.setMaxPojemnosc(3);

        MvcResult result = mockMvc.perform(post("/api/carshowroom")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(showroomDto)))
                .andExpect(status().isCreated())
                .andReturn();

        CarShowroomDto createdShowroom = objectMapper.readValue(
                result.getResponse().getContentAsString(), CarShowroomDto.class);

        // Dodaj ocenę do salonu
        RatingDto ratingDto = new RatingDto();
        ratingDto.setScore(5);
        ratingDto.setDescription("Wspaniała obsługa!");
        ratingDto.setShowroomId(createdShowroom.getId());

        mockMvc.perform(post("/api/carshowroom/rating")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ratingDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.score", is(5)))
                .andExpect(jsonPath("$.description", is("Wspaniała obsługa!")));

        // Pobierz średnią ocenę
        mockMvc.perform(get("/api/carshowroom/rating/" + createdShowroom.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string("5.0"));

        // Dodaj drugą ocenę
        RatingDto rating2Dto = new RatingDto();
        rating2Dto.setScore(3);
        rating2Dto.setDescription("Przeciętny wybór samochodów");
        rating2Dto.setShowroomId(createdShowroom.getId());

        mockMvc.perform(post("/api/carshowroom/rating")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rating2Dto)))
                .andExpect(status().isCreated());

        // Sprawdź nową średnią ocenę
        mockMvc.perform(get("/api/carshowroom/rating/" + createdShowroom.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string("4.0"));  // (5+3)/2 = 4
    }
*/
    /*
    @Test
    public void testDeleteVehicleAndShowroom() throws Exception {
        // Utwórz salon
        CarShowroomDto showroomDto = new CarShowroomDto();
        showroomDto.setNazwa("Delete Test Salon");
        showroomDto.setMaxPojemnosc(5);

        MvcResult result = mockMvc.perform(post("/api/carshowroom")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(showroomDto)))
                .andExpect(status().isCreated())
                .andReturn();

        CarShowroomDto createdShowroom = objectMapper.readValue(
                result.getResponse().getContentAsString(), CarShowroomDto.class);

        // Dodaj pojazd do salonu
        VehicleDto vehicleDto = new VehicleDto();
        vehicleDto.setMarka("Honda");
        vehicleDto.setModel("Civic");
        vehicleDto.setStan(ItemCondition.USED);
        vehicleDto.setCena(50000);
        vehicleDto.setPrzebieg(15000);
        vehicleDto.setRokProdukcji(2020);
        vehicleDto.setPojemnoscSilnika(1.5);
        vehicleDto.setShowroomId(createdShowroom.getId());

        MvcResult vehicleResult = mockMvc.perform(post("/api/vehicle")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vehicleDto)))
                .andExpect(status().isCreated())
                .andReturn();

        VehicleDto createdVehicle = objectMapper.readValue(
                vehicleResult.getResponse().getContentAsString(), VehicleDto.class);

        // Usuń pojazd
        mockMvc.perform(delete("/api/vehicle/" + createdVehicle.getId()))
                .andExpect(status().isNoContent());

        // Sprawdź, że pojazd został usunięty
        mockMvc.perform(get("/api/carshowroom/" + createdShowroom.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Usuń salon
        mockMvc.perform(delete("/api/carshowroom/" + createdShowroom.getId()))
                .andExpect(status().isNoContent());

        // Sprawdź, że salon został usunięty (próba pobrania powinna zwrócić 404)
        mockMvc.perform(get("/api/carshowroom/" + createdShowroom.getId()))
                .andExpect(status().isNotFound());
    }
    */
}