package de.hsm.macs26.injectionapp;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

@Configuration
public class DataSourceConfig {

    @Bean
    @Primary
    @ConfigurationProperties("app.datasource.postgres.lookup")
    public DataSourceProperties postgresLookupDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean(name = "postgresLookupDataSource")
    @Primary
    public DataSource postgresLookupDataSource() {
        return postgresLookupDataSourceProperties().initializeDataSourceBuilder().build();
    }

    @Bean(name = "postgresLookupJdbcTemplate")
    @Primary
    public JdbcTemplate postgresLookupJdbcTemplate(@Qualifier("postgresLookupDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean
    @ConfigurationProperties("app.datasource.postgres.blind")
    public DataSourceProperties postgresBlindDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean(name = "postgresBlindDataSource")
    public DataSource postgresBlindDataSource() {
        return postgresBlindDataSourceProperties().initializeDataSourceBuilder().build();
    }

    @Bean(name = "postgresBlindJdbcTemplate")
    public JdbcTemplate postgresBlindJdbcTemplate(@Qualifier("postgresBlindDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean
    @ConfigurationProperties("app.datasource.mysql.lookup")
    public DataSourceProperties mysqlLookupDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean(name = "mysqlLookupDataSource")
    public DataSource mysqlLookupDataSource() {
        return mysqlLookupDataSourceProperties().initializeDataSourceBuilder().build();
    }

    @Bean(name = "mysqlLookupJdbcTemplate")
    public JdbcTemplate mysqlLookupJdbcTemplate(@Qualifier("mysqlLookupDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean
    @ConfigurationProperties("app.datasource.mysql.blind")
    public DataSourceProperties mysqlBlindDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean(name = "mysqlBlindDataSource")
    public DataSource mysqlBlindDataSource() {
        return mysqlBlindDataSourceProperties().initializeDataSourceBuilder().build();
    }

    @Bean(name = "mysqlBlindJdbcTemplate")
    public JdbcTemplate mysqlBlindJdbcTemplate(@Qualifier("mysqlBlindDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }
}
