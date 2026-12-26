package com.example.properly.events.scenarios.crash;

import com.example.properly.events.shop.ShopConfig;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableAsync;
@SpringBootApplication
@Import(ShopConfig.class)
@EnableAsync
public class CrashApplication {
}
