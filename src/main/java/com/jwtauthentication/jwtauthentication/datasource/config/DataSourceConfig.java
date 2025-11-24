package com.jwtauthentication.jwtauthentication.datasource.config;

import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.orm.jpa.JpaProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.datasource.LazyConnectionDataSourceProxy;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import jakarta.persistence.EntityManagerFactory;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(basePackages = "com.jwtauthentication.jwtauthentication.repo", entityManagerFactoryRef = "entityManagerFactory", transactionManagerRef = "transactionManager")
public class DataSourceConfig {

	@Bean(name = "masterDataSource")
	@ConfigurationProperties(prefix = "spring.datasource.master")
	public DataSource masterDataSource() {
		return DataSourceBuilder.create().build();
	}

	@Bean(name = "slaveDataSource")
	@ConfigurationProperties(prefix = "spring.datasource.slave")
	public DataSource slaveDataSource() {
		return DataSourceBuilder.create().build();
	}

	@Bean
	public DataSource routingDataSource(@Qualifier("masterDataSource") DataSource master,
			@Qualifier("slaveDataSource") DataSource slave) {

		Map<Object, Object> dataSources = new HashMap<>();
		dataSources.put("MASTER", master);
		dataSources.put("SLAVE", slave);

		MasterSlaveRoutingDataSource routing = new MasterSlaveRoutingDataSource();
		routing.setDefaultTargetDataSource(master); // fallback
		routing.setTargetDataSources(dataSources);
		routing.afterPropertiesSet(); // 🔥 REQUIRED

		return routing;
	}

	/** Final datasource for JPA */
	@Bean
	public DataSource dataSource(DataSource routingDataSource) {
		return new LazyConnectionDataSourceProxy(routingDataSource);
	}

	@Bean
	public LocalContainerEntityManagerFactoryBean entityManagerFactory(EntityManagerFactoryBuilder builder,
			@Qualifier("dataSource") DataSource dataSource, JpaProperties jpaProperties) {

		return builder.dataSource(dataSource).packages("com.jwtauthentication.jwtauthentication.model") // <-- your
																										// entities
				.properties(jpaProperties.getProperties()).build();
	}

	@Bean
	public EntityManagerFactoryBuilder entityManagerFactoryBuilder(ObjectProvider<JpaProperties> jpaProperties) {
		return new EntityManagerFactoryBuilder(new HibernateJpaVendorAdapter(),
				jpaProperties.getIfAvailable().getProperties(), null);
	}

	@Bean
	public JpaTransactionManager transactionManager(@Qualifier("entityManagerFactory") EntityManagerFactory emf) {
		return new JpaTransactionManager(emf);
	}

}
