package com.studentrecordmanager.database;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DatabaseConfig {

    private static final String PROPERTIES_FILE = "/application.properties";
    private final Properties properties = new Properties();

    public DatabaseConfig() {
        loadProperties();
    }

    private void loadProperties() {
        try (InputStream inputStream = getClass().getResourceAsStream(PROPERTIES_FILE)) {
            if (inputStream == null) {
                throw new RuntimeException("Could not find " + PROPERTIES_FILE);
            }
            properties.load(inputStream);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load database configuration.", e);
        }
    }

    public String getServer() {
        return properties.getProperty("db.server", "localhost");
    }

    public String getInstance() {
        return properties.getProperty("db.instance", "SQLEXPRESS");
    }

    public String getDatabase() {
        return properties.getProperty("db.database", "StudentRecordManagerDB");
    }

    public boolean isEncrypt() {
        return Boolean.parseBoolean(properties.getProperty("db.encrypt", "true"));
    }

    public boolean isTrustServerCertificate() {
        return Boolean.parseBoolean(properties.getProperty("db.trustServerCertificate", "true"));
    }

    public boolean isIntegratedSecurity() {
        return Boolean.parseBoolean(properties.getProperty("db.integratedSecurity", "true"));
    }

    public String getConnectionUrl() {
        return String.format(
                "jdbc:sqlserver://%s;instanceName=%s;databaseName=%s;encrypt=%s;trustServerCertificate=%s;integratedSecurity=%s",
                getServer(),
                getInstance(),
                getDatabase(),
                isEncrypt(),
                isTrustServerCertificate(),
                isIntegratedSecurity()
        );
    }
}