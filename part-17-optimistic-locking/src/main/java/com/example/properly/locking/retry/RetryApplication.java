package com.example.properly.locking.retry;

import com.example.properly.locking.common.Gate;
import com.example.properly.locking.common.Journal;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import org.springframework.resilience.annotation.EnableResilientMethods;
@SpringBootApplication
@Import({Journal.class, Gate.class})
@EnableResilientMethods
public class RetryApplication {
}
