package com.example.properly.probes;

import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.jdbc.datasource.DelegatingDataSource;
import org.springframework.stereotype.Component;

/**
 * Wraps the real DataSource. While DOWN is true, every getConnection() fails, the way it does when the database
 * is restarting or the network to it blips. Static, so several app instances in one JVM share one "database".
 */
@Component
public class FlakyDatabase implements BeanPostProcessor {

    public static volatile boolean down;

    @Override
    public Object postProcessAfterInitialization(Object bean, String name) {
        if (bean instanceof DataSource ds && !(bean instanceof DelegatingDataSource)) {
            return new DelegatingDataSource(ds) {
                @Override
                public Connection getConnection() throws SQLException {
                    if (down) throw new SQLException("Connection refused: the database is unreachable");
                    return super.getConnection();
                }
            };
        }
        return bean;
    }
}
