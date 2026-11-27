package com.apothecary.order.config;

import feign.Client;
import feign.okhttp.OkHttpClient;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.cloud.loadbalancer.support.LoadBalancerClientFactory;
import org.springframework.cloud.openfeign.loadbalancer.FeignBlockingLoadBalancerClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures Feign to use OkHttpClient wrapped with Spring Cloud LoadBalancer.
 *
 * Problem: The default Feign HttpURLConnection does NOT support HTTP PATCH,
 * causing all inter-service stock reduction calls to fail.
 *
 * Solution: OkHttpClient supports PATCH, but wrapping it with
 * FeignBlockingLoadBalancerClient ensures Eureka service discovery still works.
 */
@Configuration
public class FeignConfig {

    @Bean
    public Client feignClient(LoadBalancerClient loadBalancerClient,
                              LoadBalancerClientFactory loadBalancerClientFactory) {
        return new FeignBlockingLoadBalancerClient(
                new OkHttpClient(),
                loadBalancerClient,
                loadBalancerClientFactory
        );
    }
}

