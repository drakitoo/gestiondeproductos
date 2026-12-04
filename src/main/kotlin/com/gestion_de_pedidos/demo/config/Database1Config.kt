package com.gestion_de_pedidos.demo.config

import jakarta.persistence.EntityManagerFactory
import javax.sql.DataSource
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.jdbc.DataSourceBuilder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.data.jpa.repository.config.EnableJpaRepositories
import org.springframework.orm.jpa.JpaTransactionManager
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter
import org.springframework.transaction.PlatformTransactionManager

@Configuration
@EnableJpaRepositories(
    basePackages = ["com.gestion_de_pedidos.demo.repository.db1"],
    entityManagerFactoryRef = "db1EntityManagerFactory",
    transactionManagerRef = "db1TransactionManager"
)
class Database1Config {

    @Primary
    @Bean(name = ["db1DataSource"])
    @ConfigurationProperties(prefix = "app.datasource.db1")
    fun dataSource(): DataSource {
        return DataSourceBuilder.create().build()
    }

    @Primary
    @Bean(name = ["db1EntityManagerFactory"])
    fun entityManagerFactory(
        @Qualifier("db1DataSource") dataSource: DataSource
    ): LocalContainerEntityManagerFactoryBean {
        val em = LocalContainerEntityManagerFactoryBean()
        em.dataSource = dataSource
        em.setPackagesToScan("com.gestion_de_pedidos.demo.model.db1") // Usamos el método setter en lugar de asignación directa
        em.jpaVendorAdapter = HibernateJpaVendorAdapter()
        return em
    }

    @Primary
    @Bean(name = ["db1TransactionManager"])
    fun transactionManager(
        @Qualifier("db1EntityManagerFactory") entityManagerFactory: EntityManagerFactory
    ): PlatformTransactionManager {
        return JpaTransactionManager(entityManagerFactory)
    }
}