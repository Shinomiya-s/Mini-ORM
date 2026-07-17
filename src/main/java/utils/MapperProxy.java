package utils;

import annotation.TableField;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MapperProxy implements InvocationHandler {
    private final String simpleName;
    private final List<String> fieldNames;
    private final StringBuilder sqlBuilder;
    private final Connection connection;
    private final Class<?> clazz;
    private final ConnectionPool pool;

    public MapperProxy(String simpleName, List<String> fieldNames, StringBuilder sqlBuilder, Connection connection, Class<?> clazz, ConnectionPool pool) {
        this.simpleName = simpleName;
        this.fieldNames = fieldNames;
        this.sqlBuilder = sqlBuilder;
        this.connection = connection;
        this.clazz = clazz;
        this.pool = pool;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws SQLException, InstantiationException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        StringBuilder sql = new StringBuilder();
        if(method.getName().equals("selectById")) {
            sql.append("SELECT ").append(sqlBuilder).append(" FROM ").append(simpleName).append(" WHERE ").append(fieldNames.getFirst()).append(" = ?");
            PreparedStatement ps = connection.prepareStatement(sql.toString());
            ps.setObject(1, args[0]);
            ResultSet rs = ps.executeQuery();
            Object o = clazz.getDeclaredConstructor().newInstance();
            if (rs.next()) {
                for (Field field : clazz.getDeclaredFields()) {
                    field.setAccessible(true);
                    TableField tf = field.getAnnotation(TableField.class);
                    field.set(o, rs.getObject(tf.value()));
                }
            }
            pool.returnConnection(connection);
            return o;
        } else if (method.getName().equals("deleteById")) {
            sql.append("DELETE FROM ").append(simpleName).append(" WHERE ").append(fieldNames.get(0)).append(" = ?");
            PreparedStatement ps = connection.prepareStatement(sql.toString());
            ps.setObject(1, args[0]);
            ps.executeUpdate();
            pool.returnConnection(connection);
            return null;
        } else if (method.getName().equals("insert")) {
            StringBuilder fields = new StringBuilder();
            StringBuilder values = new StringBuilder();
            for (Field field : clazz.getDeclaredFields()) {
                field.setAccessible(true);
                TableField tf = field.getAnnotation(TableField.class);
                fields.append(tf.value()).append(" , ");
                values.append("?, ");
            }
            fields.deleteCharAt(fields.length() - 2);
            values.deleteCharAt(values.length() - 2);
            sql.append("INSERT INTO ").append(simpleName).append(" (").append(fields).append(")").append(" VALUES (").append(values).append(")");
            PreparedStatement ps = connection.prepareStatement(sql.toString());
            int i = 1;
            for (Field field : clazz.getDeclaredFields()) {
                field.setAccessible(true);
                ps.setObject(i++, field.get(args[0]));
            }
            ps.executeUpdate();
            pool.returnConnection(connection);
            return null;
        } else if (method.getName().equals("selectList")) {
            sql.append("SELECT ").append(sqlBuilder).append(" FROM ").append(simpleName);
            PreparedStatement ps = connection.prepareStatement(sql.toString());
            ResultSet rs = ps.executeQuery();
            List<Object> list = new ArrayList<>();
            while (rs.next()) {
                Object o = clazz.getDeclaredConstructor().newInstance();
                for (Field field : clazz.getDeclaredFields()) {
                    field.setAccessible(true);
                    TableField tf = field.getAnnotation(TableField.class);
                    field.set(o, rs.getObject(tf.value()));
                }
                list.add(o);
            }
            pool.returnConnection(connection);
            return list;
        } else if (method.getName().equals("updateById")) {
            StringBuilder fields = new StringBuilder();
            StringBuilder values = new StringBuilder();
            for (Field field : clazz.getDeclaredFields()) {
                field.setAccessible(true);
                TableField tf = field.getAnnotation(TableField.class);
                fields.append(tf.value()).append("=?, ");
            }
            fields.delete(fields.length() - 2, fields.length());
            sql.append("UPDATE ").append(simpleName).append(" SET ").append(fields).append(" WHERE ").append(fieldNames.getFirst()).append(" = ?");
            PreparedStatement ps = connection.prepareStatement(sql.toString());
            int i = 1;
            for (Field field : clazz.getDeclaredFields()) {
                field.setAccessible(true);
                ps.setObject(i++, field.get(args[0]));
            }
            Field idField = clazz.getDeclaredFields()[0];
            idField.setAccessible(true);
            ps.setObject(i, idField.get(args[0]));
            ps.executeUpdate();
            pool.returnConnection(connection);
            return null;
        }
        pool.returnConnection(connection);
        return null;
    }
}