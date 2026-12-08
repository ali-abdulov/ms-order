package com.ali.msorder.client;

import com.ali.msorder.dto.CourierResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "ms-courier", url = "${services.courier.url}")
public interface CourierClient {

    @GetMapping("/available/first")
    CourierResponseDto getFirstAvailableCourier();
}