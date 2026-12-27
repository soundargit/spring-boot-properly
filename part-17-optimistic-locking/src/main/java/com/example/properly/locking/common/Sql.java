package com.example.properly.locking.common;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.hibernate.resource.jdbc.spi.StatementInspector;

/** Hibernate calls this with every SQL statement it sends; the tests print the UPDATEs. */
public class Sql implements StatementInspector {

    public static final List<String> STATEMENTS = new CopyOnWriteArrayList<>();

    @Override
    public String inspect(String sql) {
        STATEMENTS.add(Thread.currentThread().getName() + ": " + sql);
        return sql;
    }
}
