package com.mitocode.rest.bookingorchestratorservice.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "services")
public class ServiceUrlsProperties {

    private ServiceUrl movieService = new ServiceUrl();
    private ServiceUrl bookingService = new ServiceUrl();

    public ServiceUrl getMovieService() {
        return movieService;
    }

    public void setMovieService(ServiceUrl movieService) {
        this.movieService = movieService;
    }

    public ServiceUrl getBookingService() {
        return bookingService;
    }

    public void setBookingService(ServiceUrl bookingService) {
        this.bookingService = bookingService;
    }

    public static class ServiceUrl {
        private String url;

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }
    }
}
