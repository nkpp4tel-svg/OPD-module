package com.opd;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class OpdIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullOpdFlowWorksEndToEnd() throws Exception {
        // 1. Register new patient
        MvcResult patientRes = mockMvc.perform(post("/api/patients")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "name", "Kiran Deshmukh",
                    "gender", "Male",
                    "age", 39,
                    "phoneNumber", "9898989898"
                ))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name", is("Kiran Deshmukh")))
            .andExpect(jsonPath("$.phoneNumber", is("9898989898")))
            .andReturn();

        JsonNode patientJson = objectMapper.readTree(patientRes.getResponse().getContentAsString());
        long patientId = patientJson.get("id").asLong();

        // 2. Search patient by name and by phone
        mockMvc.perform(get("/api/patients").param("search", "Kiran"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].name", is("Kiran Deshmukh")));

        mockMvc.perform(get("/api/patients").param("search", "9898989898"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].id", is((int) patientId)));

        // 3. Book an appointment for today
        String todayIso = LocalDateTime.now().withSecond(0).withNano(0).toString();
        MvcResult apptRes = mockMvc.perform(post("/api/appointments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "patientId", patientId,
                    "doctorName", "Dr. Ananya Rao (General Medicine)",
                    "appointmentDateTime", todayIso
                ))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status", is("SCHEDULED")))
            .andReturn();

        long appointmentId = objectMapper.readTree(apptRes.getResponse().getContentAsString())
            .get("id").asLong();

        // 4. List today's appointments
        mockMvc.perform(get("/api/appointments/today"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        // 5. Complete consultation with vitals and short notes
        mockMvc.perform(post("/api/consultations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "appointmentId", appointmentId,
                    "bloodPressure", "124/82 mmHg",
                    "temperature", "99.1 °F",
                    "pulseRate", 78,
                    "notes", "Mild throat irritation. Prescribed warm saline gargles."
                ))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.bloodPressure", is("124/82 mmHg")))
            .andExpect(jsonPath("$.temperature", is("99.1 °F")));

        // 6. Verify appointment is now marked COMPLETED and duplicate completion is rejected
        mockMvc.perform(get("/api/appointments/{id}", appointmentId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status", is("COMPLETED")));

        mockMvc.perform(post("/api/consultations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "appointmentId", appointmentId,
                    "bloodPressure", "120/80 mmHg",
                    "temperature", "98.6 °F",
                    "notes", "Duplicate attempt"
                ))))
            .andExpect(status().isConflict());

        // 7. View completed consultations for the patient
        mockMvc.perform(get("/api/consultations/patient/{patientId}", patientId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].notes", is("Mild throat irritation. Prescribed warm saline gargles.")));

        // 8. Verify sample reports endpoint
        mockMvc.perform(get("/api/reports/summary"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalPatients", greaterThanOrEqualTo(1)))
            .andExpect(jsonPath("$.totalCompletedConsultations", greaterThanOrEqualTo(1)));
    }

    @Test
    void validationAndAuthFlowsWorkProperly() throws Exception {
        // Validation check on blank patient registration
        mockMvc.perform(post("/api/patients")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "name", "",
                    "gender", "Female",
                    "age", -5,
                    "phoneNumber", "12"
                ))))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.fieldErrors.name").exists())
            .andExpect(jsonPath("$.fieldErrors.age").exists());

        // Basic login success & /me verification
        MvcResult loginRes = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "username", "doctor",
                    "password", "doctor123"
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.role", is("DOCTOR")))
            .andReturn();

        String token = objectMapper.readTree(loginRes.getResponse().getContentAsString())
            .get("token").asText();

        mockMvc.perform(get("/api/auth/me")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.username", is("doctor")));

        // Invalid login returns 401
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "username", "doctor",
                    "password", "wrong"
                ))))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void addDoctorAndPreventDuplicates() throws Exception {
        mockMvc.perform(post("/api/doctors")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "name", "Dr. Nisha Kapoor",
                    "specialization", "Dermatology"
                ))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name", is("Dr. Nisha Kapoor")))
            .andExpect(jsonPath("$.displayName", is("Dr. Nisha Kapoor (Dermatology)")));

        mockMvc.perform(post("/api/doctors")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "name", "Dr. Nisha Kapoor",
                    "specialization", "Dermatology"
                ))))
            .andExpect(status().isConflict());

        mockMvc.perform(get("/api/doctors"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(6))));
    }
}
