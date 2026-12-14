package com.example.properly.validation;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** The pre-6.1 habit: @Validated on the controller class. Same parameter, same constraints. */
@RestController
@Validated
@RequestMapping("/legacy/payments")
public class LegacyPaymentController {

    @GetMapping
    public List<String> recent(@RequestParam @Min(1) @Max(100) int limit) {
        return List.of();
    }
}
