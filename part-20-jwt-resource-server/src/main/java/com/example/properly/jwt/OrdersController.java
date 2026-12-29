package com.example.properly.jwt;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrdersController {

    /** Who the API thinks the caller is, and which authorities it gave them. */
    @GetMapping("/api/me")
    Map<String, Object> me(Authentication auth) {
        List<String> authorities = auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).sorted().toList();
        return Map.of("name", auth.getName(), "authorities", authorities);
    }

    @GetMapping("/api/orders")
    List<Map<String, Object>> orders() {
        return List.of(Map.of("id", 1, "totalPence", 4999));
    }

    @PostMapping("/api/orders")
    ResponseEntity<Map<String, Object>> create() {
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", 2));
    }

    @GetMapping("/api/admin/stats")
    Map<String, Integer> stats() {
        return Map.of("orders", 2);
    }
}
