package com.jwtauthentication.jwtauthentication.datasource.config;

import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class DataSourceAspect {

	@Before("@annotation(org.springframework.transaction.annotation.Transactional) && @annotation(transactional)")
	public void setDataSource(org.springframework.transaction.annotation.Transactional transactional) {
		if (transactional.readOnly()) {
			DbContextHolder.set(DbType.SLAVE);
		} else {
			DbContextHolder.set(DbType.MASTER);
		}
	}

	@After("@annotation(org.springframework.transaction.annotation.Transactional)")
	public void resetDataSource() {
		DbContextHolder.reset();
	}
}
