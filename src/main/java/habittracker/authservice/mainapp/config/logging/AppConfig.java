package habittracker.authservice.mainapp.config.logging;

import jakarta.persistence.EntityManagerFactory;
import liquibase.integration.spring.SpringLiquibase;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(
        entityManagerFactoryRef = "authServiceEntityManagerFactory",
        transactionManagerRef = "authServiceTransactionManager",
        basePackages = {"habittracker.authservice.mainapp.repository"}
)
public class AppConfig {

    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    @Primary
    @Bean
    @ConfigurationProperties("spring.datasource.auth-service-db")
    public DataSourceProperties authServiceDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Primary
    @Bean(name = "authServiceDataSource")
    public DataSource authServiceDataSource() {
        return authServiceDataSourceProperties().initializeDataSourceBuilder().build();
    }

    @Primary
    @Bean(name = "liquibaseAuthService")
    public SpringLiquibase liquibaseAuthService(@Qualifier("authServiceDataSource") DataSource authServiceDataSource) {
        SpringLiquibase liquibase = new SpringLiquibase();
        liquibase.setDataSource(authServiceDataSource);
        liquibase.setChangeLog("classpath:/mainapp/changelog.yaml");
        return liquibase;
    }

    @Primary
    @Bean(name = "authServiceEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean authServiceEntityManagerFactory(
            EntityManagerFactoryBuilder builder
    ) {
        return builder.dataSource(authServiceDataSource())
                .packages("habittracker.authservice.mainapp.entity")
                .persistenceUnit("auth-service")
                .build();
    }

    @Primary
    @Bean(name = "authServiceTransactionManager")
    public PlatformTransactionManager authServiceTransactionManager(
            @Qualifier("authServiceEntityManagerFactory") EntityManagerFactory
                    authServiceEntityManagerFactory
    ) {
        return new JpaTransactionManager(authServiceEntityManagerFactory);
    }
}
