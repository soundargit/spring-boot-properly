package com.example.properly.modulith.app;

import com.example.properly.modulith.shop.ShopConfig;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@Import(ShopConfig.class)
public class ModulithApplication {
}
