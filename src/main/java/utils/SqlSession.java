package utils;

import annotation.TableField;
import annotation.TableName;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Proxy;
import java.lang.reflect.Type;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class SqlSession {
    private final ConnectionPool pool;

    public SqlSession() throws Exception {
        pool = new ConnectionPool(5);
    }
    public <T> T getMapper(Class<T> mapperClass) {
        Type[] types = mapperClass.getGenericInterfaces();
        ParameterizedType pt = (ParameterizedType) types[0];
        Type actualType = pt.getActualTypeArguments()[0];
        Class<?> clazz = (Class<?>) actualType;
        TableName annotation = clazz.getAnnotation(TableName.class);
        String tableName = annotation.value();
        List<String> fieldNames = new ArrayList<>();
        Connection connection = pool.getConnection();
        for (Field field : clazz.getDeclaredFields()) {
            TableField tf = field.getAnnotation(TableField.class);
            fieldNames.add(tf.value());
        }
        StringBuilder sqlBuilder = new StringBuilder();
        for (String fieldName : fieldNames) {
            sqlBuilder.append(fieldName).append(",");
        }
        sqlBuilder.deleteCharAt(sqlBuilder.length() - 1);
        MapperProxy mapperProxy = new MapperProxy(tableName, fieldNames, sqlBuilder, connection, clazz, pool);
        return (T) Proxy.newProxyInstance(
                mapperClass.getClassLoader(),
                new Class[]{mapperClass},
                mapperProxy
        );
    }
}