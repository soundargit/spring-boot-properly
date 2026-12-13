package com.example.properly.autoconfig.greeting;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("greeting")
public record GreetingProperties(@DefaultValue("Hello") String prefix) { }
