package com.example.properly.async;

import java.util.Map;

import org.slf4j.MDC;
import org.springframework.core.task.TaskDecorator;

/**
 * Copies the caller's logging context onto the thread that runs the task,
 * and clears it afterwards so the pooled thread doesn't keep it.
 */
public class MdcTaskDecorator implements TaskDecorator {

    @Override
    public Runnable decorate(Runnable task) {
        Map<String, String> callerContext = MDC.getCopyOfContextMap();   // on the caller's thread
        return () -> {                                                   // on the pool's thread
            if (callerContext != null) {
                MDC.setContextMap(callerContext);
            }
            try {
                task.run();
            }
            finally {
                MDC.clear();
            }
        };
    }
}
