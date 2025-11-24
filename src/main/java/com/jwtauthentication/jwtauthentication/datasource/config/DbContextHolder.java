package com.jwtauthentication.jwtauthentication.datasource.config;


public class DbContextHolder {
	private static final ThreadLocal<DbType> context = new ThreadLocal<>();

	public static void set(DbType dbType) {
		context.set(dbType);
	}

	public static DbType get() {
		return context.get();
	}

	public static void reset() {
		context.set(DbType.MASTER);
	}
}
