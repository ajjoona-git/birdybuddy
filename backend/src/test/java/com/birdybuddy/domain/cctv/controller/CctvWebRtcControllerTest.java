package com.birdybuddy.domain.cctv.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "app.media-proxy.public-whep-base-url=http://media-proxy.example.com:8889")
class CctvWebRtcControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void returnsWhepStreamInfoForCamera() throws Exception {
        jdbcTemplate.update("""
                insert into airport (airport_id, name, iata_code, icao_code, lat, lon)
                values (?, ?, ?, ?, ?, ?)
                """, 1, "Test Airport", "TST", "RKTT", 36.0, 127.0);

        jdbcTemplate.update("""
                insert into camera (
                    camera_id, airport_id, name, stream_url, lat, lon, map_x, map_y, heading_deg, fov_deg, is_active, created_at
                )
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, current_timestamp)
                """, 7, 1, "CCTV-07", "rtsp://media-proxy:8554/airport-1/camera-7", 36.0, 127.0, 0.5, 0.5, 90, 60, true);

        mockMvc.perform(get("/api/cctv/webrtc").param("cctvId", "7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.cctvId").value(7))
                .andExpect(jsonPath("$.data.streamPath").value("airport-1/camera-7"))
                .andExpect(jsonPath("$.data.sourceStreamUrl").value("rtsp://media-proxy:8554/airport-1/camera-7"))
                .andExpect(jsonPath("$.data.whepUrl").value("http://media-proxy.example.com:8889/airport-1/camera-7/whep"));
    }

    @Test
    void returnsNotFoundWhenCameraDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/cctv/webrtc").param("cctvId", "999"))
                .andExpect(status().isNotFound());
    }
}
