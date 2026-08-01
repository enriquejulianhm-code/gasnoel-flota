package com.gasnoel.flota.dao;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Proveedor de conexiones a MySQL. Lee db.properties del classpath.
 * En un ambiente productivo (Coordinador de Infraestructura) se sustituiria
 * por un DataSource / pool JNDI de GlassFish.
 */
public final class Database {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = Database.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("No se encontro db.properties en el classpath");
            }
            PROPS.load(in);
            Class.forName(PROPS.getProperty("db.driver"));
        } catch (Exception e) {
            throw new ExceptionInInitializerError("Error inicializando la base de datos: " + e.getMessage());
        }
    }

    private Database() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                PROPS.getProperty("db.url"),
                PROPS.getProperty("db.user"),
                PROPS.getProperty("db.password"));
    }

    public static String prop(String key) {
        return PROPS.getProperty(key);
    }
}
