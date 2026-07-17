package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.LinkedList;
import java.util.Properties;

public class ConnectionPool {
    private final LinkedList<Connection> pool = new LinkedList<>();
    private final int size;

    public ConnectionPool(int size) throws Exception {
        this.size = size;
        Properties props = new Properties();
        props.load(ConnectionPool.class.getClassLoader().getResourceAsStream("application.properties"));
        String url = props.getProperty("jdbc.url");
        String username = props.getProperty("jdbc.username");
        String password = props.getProperty("jdbc.password");
        for (int i = 0; i < size; i++) {
            pool.offer(DriverManager.getConnection(url, username, password));
        }
    }

    public Connection getConnection() {
        return pool.poll();
    }

    public void returnConnection(Connection connection) {
        pool.offer(connection);
    }
}