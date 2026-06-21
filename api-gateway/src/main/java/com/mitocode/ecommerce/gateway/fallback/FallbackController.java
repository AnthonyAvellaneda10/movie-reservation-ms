package com.mitocode.ecommerce.gateway.fallback;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

@Profile("cases")
@RestController
public class FallbackController {

    private static final Logger log = LoggerFactory.getLogger(FallbackController.class);

    @RequestMapping(value = "/payment-fallback")
    public ProblemDetail paymentFallback() {
        log.warn("Circuit Breaker open — redirecting to payment fallback");
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Payment service is temporarily unavailable. Please try again in a few moments."
        );
    }

}
