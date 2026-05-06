package com.kesavan.vehicle.controller;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import java.util.*;

@RestController
public class ScheduleController {

    @Value("${api.url}")
    private String baseUrl;

    @Value("${api.token}")
    private String token;

    private RestTemplate restTemplate = new RestTemplate();

    @GetMapping("/schedule")
    public Map<Integer, List<Map<String, Object>>> getSchedule() {

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        // 1. Get depots
        ResponseEntity<Map> depotsRes = restTemplate.exchange(
                baseUrl + "/depots",
                HttpMethod.GET,
                entity,
                Map.class
        );

        List<Map<String, Object>> depots =
                (List<Map<String, Object>>) depotsRes.getBody().get("depots");

        // 2. Get vehicles
        ResponseEntity<Map> vehiclesRes = restTemplate.exchange(
                baseUrl + "/vehicles",
                HttpMethod.GET,
                entity,
                Map.class
        );

        List<Map<String, Object>> tasks =
                (List<Map<String, Object>>) vehiclesRes.getBody().get("vehicles");

        // 3. Sort by Impact (priority)
        tasks.sort((a, b) ->
                (int) b.get("Impact") - (int) a.get("Impact"));

        Map<Integer, List<Map<String, Object>>> result = new HashMap<>();

        // 4. Assign tasks
        for (Map<String, Object> depot : depots) {

            int hours = (int) depot.get("MechanicHours");
            int id = (int) depot.get("ID");

            int used = 0;
            List<Map<String, Object>> selected = new ArrayList<>();

            for (Map<String, Object> task : tasks) {
                int duration = (int) task.get("Duration");

                if (used + duration <= hours) {
                    selected.add(task);
                    used += duration;
                }
            }

            result.put(id, selected);
        }

        return result;
    }
}
