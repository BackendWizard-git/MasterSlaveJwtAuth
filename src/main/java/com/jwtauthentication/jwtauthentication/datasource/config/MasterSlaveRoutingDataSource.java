package com.jwtauthentication.jwtauthentication.datasource.config;

import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

public class MasterSlaveRoutingDataSource extends AbstractRoutingDataSource {

	@Override
	protected Object determineCurrentLookupKey() {
		DbType currentEnvironment = DbContextHolder.get();
		System.out.println("Routing to DB = " + currentEnvironment);
		return currentEnvironment != null ? currentEnvironment : DbType.MASTER;
	}
}
