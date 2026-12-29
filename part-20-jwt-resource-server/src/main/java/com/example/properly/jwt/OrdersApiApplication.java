package com.example.properly.jwt;

import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * An order API that accepts JWT bearer tokens. Each test starts it with one security configuration from the
 * jwtchains package, which component scanning doesn't see.
 */
@SpringBootApplication
public class OrdersApiApplication {}
