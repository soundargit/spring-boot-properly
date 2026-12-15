package com.example.properly.httpclients;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.service.registry.ImportHttpServices;

/** Registers RatesClient as a bean in the "rates" group; Boot configures the group from properties. */
@Configuration(proxyBeanMethods = false)
@ImportHttpServices(group = "rates", types = RatesClient.class)
public class RatesClientConfig { }
