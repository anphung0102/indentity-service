package com.codev.identityservice.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.codev.identityservice.dto.request.JobCreationRequest;
import com.codev.identityservice.dto.response.JobResponse;
import com.codev.identityservice.entity.JobStatus;
import com.codev.identityservice.service.JobService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@WebMvcTest(JobController.class)
@AutoConfigureMockMvc(addFilters = false)
class JobControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockBean
        private JobService jobService;

        @Test
        void createJob_validRequest_success() throws Exception {
                JobCreationRequest request = JobCreationRequest.builder()
                                .title("Java Developer")
                                .description("Build APIs")
                                .region("HCM")
                                .salary(new BigDecimal("1000.00"))
                                .status(JobStatus.OPEN)
                                .requiredSkills(Set.of("Java", "Spring"))
                                .expiryDate(LocalDate.now().plusDays(10))
                                .build();

                JobResponse response = JobResponse.builder()
                                .id("job-1")
                                .title(request.getTitle())
                                .description(request.getDescription())
                                .region(request.getRegion())
                                .salary(request.getSalary())
                                .status(request.getStatus())
                                .requiredSkills(request.getRequiredSkills())
                                .expiryDate(request.getExpiryDate())
                                .build();

                Mockito.when(jobService.create(ArgumentMatchers.any())).thenReturn(response);

                ObjectMapper objectMapper = new ObjectMapper();
                objectMapper.registerModule(new JavaTimeModule());

                mockMvc.perform(
                                post("/jobs").contentType(MediaType.APPLICATION_JSON)
                                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("code").value(1000))
                                .andExpect(jsonPath("result.id").value("job-1"))
                                .andExpect(jsonPath("result.status").value("OPEN"));
        }

        @Test
        void createJob_missingTitle_fail() throws Exception {
                String payload = "{\"description\":\"Build APIs\",\"region\":\"HCM\",\"salary\":1000,\"status\":\"OPEN\",\"requiredSkills\":[\"Java\"],\"expiryDate\":\""
                                + LocalDate.now().plusDays(10) + "\"}";

                mockMvc.perform(post("/jobs").contentType(MediaType.APPLICATION_JSON).content(payload))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("code").value(1101));
        }

        @Test
        void getAllJobs_success() throws Exception {
                Mockito.when(jobService.getAll()).thenReturn(List.of(JobResponse.builder().id("job-1").build()));

                mockMvc.perform(get("/jobs"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("code").value(1000))
                                .andExpect(jsonPath("result[0].id").value("job-1"));
        }

        @Test
        void searchJobs_withKeywordIndustryRegion_success() throws Exception {
                Mockito.when(jobService.search("java", "ind-1", "HCM"))
                                .thenReturn(List.of(JobResponse.builder().id("job-1").build()));

                mockMvc.perform(get("/jobs/search")
                                .param("q", "java")
                                .param("industryId", "ind-1")
                                .param("region", "HCM"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("code").value(1000))
                                .andExpect(jsonPath("result[0].id").value("job-1"));
        }
}
