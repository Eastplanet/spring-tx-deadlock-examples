package com.example.demo.exam3;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
import java.util.Map;

// exam3를 사용할 때만 주석 제거, yml 파일의 maximum 제한과 중복됨
//@Configuration
public class DataSourceConfig {

    @Bean
    public DataSource aDataSource() {
        HikariDataSource ds = new HikariDataSource();
        ds.setJdbcUrl("jdbc:h2:mem:demo");
        ds.setDriverClassName("org.h2.Driver");
        ds.setUsername("sa");
        ds.setPassword("");
        ds.setPoolName("A-Connection-Pool");
        ds.setMaximumPoolSize(1);
        return ds;
    }

    @Bean
    public DataSource bDataSource() {
        HikariDataSource ds = new HikariDataSource();
        ds.setJdbcUrl("jdbc:h2:mem:demo");
        ds.setDriverClassName("org.h2.Driver");
        ds.setUsername("sa");
        ds.setPassword("");
        ds.setPoolName("B-Connection-Pool");
        ds.setMaximumPoolSize(1);
        return ds;
    }

    @Bean
    @Primary
    public DataSource dataSource() {
        RoutingDataSource routingDataSource = new RoutingDataSource();

        routingDataSource.setTargetDataSources(Map.of(
                DataSourceType.A_CONNECTION, aDataSource(),
                DataSourceType.B_CONNECTION, bDataSource()
        ));
        routingDataSource.setDefaultTargetDataSource(aDataSource());

        return routingDataSource;
    }
}
