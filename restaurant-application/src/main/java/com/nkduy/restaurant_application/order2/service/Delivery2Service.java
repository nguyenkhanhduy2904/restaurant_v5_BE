package com.nkduy.restaurant_application.order2.service;

import com.nkduy.restaurant_application.exception.OutOfRangeDeliveryException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.JsonNode;

@Service
@RequiredArgsConstructor
public class Delivery2Service {

    private final RestTemplate rest = new RestTemplate();

    @Value("${trackasia.api-key}")
    private String apiKey;

    public double distanceKm(double fromLat, double fromLng, double toLat, double toLng) {
        String url = "https://maps.track-asia.com/route/v2/directions/json"
                + "?origin={fromLat},{fromLng}&destination={toLat},{toLng}"
                + "&mode=motorcycling&key={key}";

        JsonNode body = rest.getForObject(url, JsonNode.class,
                fromLat, fromLng, toLat, toLng, apiKey);

        if (body == null || !"OK".equals(body.path("status").asText())) {
            throw new IllegalStateException("TrackAsia routing failed");
        }

        JsonNode distance = body.path("routes").path(0).path("legs").path(0)
                .path("distance").path("value");
        if (distance.isMissingNode()) {
            throw new IllegalStateException("TrackAsia returned no route");
        }
        return distance.asDouble() / 1000.0;
    }

    public long fee(double km) {
        if(km<=-1) throw new RuntimeException("Distance is not set, please set distance before calculate delivery fee");
        if (km < 1)  return 0;
        if (km < 5)  return 10_000;
        if (km < 10) return 10_000 + (long) Math.ceil(km - 5) * 3_000;
        if (km < 20) return 25_000 + (long) Math.ceil(km - 10) * 5_000;
        throw new OutOfRangeDeliveryException("Delivery fee is out of range");
    }



}
