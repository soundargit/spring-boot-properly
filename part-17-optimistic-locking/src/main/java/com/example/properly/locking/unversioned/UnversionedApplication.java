package com.example.properly.locking.unversioned;

import com.example.properly.locking.common.Gate;
import com.example.properly.locking.common.Journal;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import({Journal.class, Gate.class})
public class UnversionedApplication {
}
