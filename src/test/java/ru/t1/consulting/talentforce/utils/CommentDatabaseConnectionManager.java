package ru.t1.consulting.talentforce.utils;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.sql2o.Connection;
import org.sql2o.Sql2o;
import org.sql2o.quirks.PostgresQuirks;
import ru.t1.consulting.talentforce.TFProject;
import ru.t1.consulting.talentforce.config.TestConfig;

public class CommentDatabaseConnectionManager implements TFProject {

    private static final PostgresQuirks quirks = new PostgresQuirks() {
        {
            converters.put(Boolean.class, new BooleanSmallintConverter());
        }
    };

    private final Sql2o sql2o;

    public CommentDatabaseConnectionManager() {
        this.sql2o = new Sql2o(createDataSource(), quirks);
    }

    private HikariDataSource createDataSource() {
        HikariConfig config = new HikariConfig();
        config.setMaximumPoolSize(10);

        if (TestConfig.config == null) {
            throw new IllegalStateException("TestConfig.config не инициализирован. " +
                    "Убедитесь, что TestConfig загружен перед созданием CommentDatabaseConnectionManager");
        }

        String baseUrl = TFProject.isRemote ?
                TestConfig.config.commentDataBaseInnerUrl() :
                TestConfig.config.commentDataBaseOuterUrl();

        if (baseUrl == null) {
            String configType = TFProject.isRemote ? "inner" : "outer";
            throw new IllegalStateException("Database URL (" + configType + ") не настроен в TestConfig.config");
        }

        String dataBaseURL = baseUrl + TFProject.autoRec;

        config.setJdbcUrl(dataBaseURL);
        config.setUsername(TestConfig.config.commentDataBaseUser());
        config.setPassword(TestConfig.config.commentDataBasePass());
        config.setAutoCommit(false);
        config.setMaxLifetime(600000);
        config.setConnectionTimeout(10000);
        config.setValidationTimeout(5000);

        return new HikariDataSource(config);
    }

    public Connection open() {
        try {
            return sql2o.open();
        } catch (Exception e) {
            throw new RuntimeException("Не удалось открыть соединение с базой данных комментариев", e);
        }
    }

    public Connection beginTransaction() {
        try {
            return sql2o.beginTransaction();
        } catch (Exception e) {
            throw new RuntimeException("Не удалось начать транзакцию в базе комментариев", e);
        }
    }
}