package com.nkduy.restaurant_application.statistic;

import org.springframework.security.access.prepost.PreAuthorize;
import com.nkduy.restaurant_application.auth.dto.ApiResponse;
import com.nkduy.restaurant_application.product.dto.response.StatisticResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/statistic")
@RequiredArgsConstructor
public class StatisticController {

    private final StatisticService statisticService;


    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/statistic-info")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<StatisticResponse> getStatisticInfo(
            @RequestParam Instant from,
            @RequestParam Instant to
    ) {
        return ApiResponse.ok(statisticService.getStatisticInfo(from, to));
    }
}
