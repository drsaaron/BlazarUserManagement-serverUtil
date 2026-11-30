/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.blazartech.blazarusermanagement.products.serverutil;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * a health indicator that will call an actuator health service for another
 * application.
 *
 * @author AAR1069
 */
public class ActuatorServiceBasedHealthIndicator implements HealthIndicator {

    private static final Logger logger = LoggerFactory.getLogger(ActuatorServiceBasedHealthIndicator.class);

    private final String healthURL;
    private final RestClient restClient;

    public ActuatorServiceBasedHealthIndicator(String healthURL, RestClient restTemplate) {
        this.healthURL = healthURL;
        this.restClient = restTemplate;
    }

    public Health checkHealthFromURL(String url) {
        // can we successfully query the health URL?
        try {
            HealthResponse healthResponse = restClient.get().uri(url).retrieve().body(HealthResponse.class);

            // if we're here, all good.
            if (healthResponse != null) {
                Health.Builder builder = switch (healthResponse.getStatus()) {
                    case "UP" -> Health.up();
                    case "DOWN" -> Health.down();
                    default -> Health.unknown();
                };

                return builder.withDetail("status", healthResponse.getStatus()).withDetail("healthCheckURL", url).build();

            } else {
                throw new RestClientException("Unable to read health from " + url);
            }
        } catch (RestClientException e) {
            return Health.down().withException(e).build();
        }

    }

    @Override
    public Health health() {
        return checkHealthFromURL(healthURL);
    }
}
