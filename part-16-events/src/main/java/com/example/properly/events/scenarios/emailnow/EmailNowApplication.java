package com.example.properly.events.scenarios.emailnow;

import com.example.properly.events.shop.ShopConfig;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import(ShopConfig.class)
public class EmailNowApplication {
}
