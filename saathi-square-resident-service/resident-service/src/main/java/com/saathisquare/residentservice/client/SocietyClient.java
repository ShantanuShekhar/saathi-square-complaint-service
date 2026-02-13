package com.saathisquare.residentservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.saathisquare.residentservice.dto.response.SocietyResponse;
import com.saathisquare.residentservice.util.Response;

@FeignClient(name = "society-service", url = "${society-service.base-url}")
public interface SocietyClient {

    @GetMapping("/api/societies/{societyId}/{username}")
    ResponseEntity<Response<SocietyResponse>> getSocietyById(
            @PathVariable("societyId") String societyId,
            @PathVariable("username") String username);
}

