package com.jwtauthentication.jwtauthentication.datasource.config;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Aspect
@Component
@Slf4j
public class DataSourceRoutingAspect {

	@Pointcut("execution(* com.jwtauthentication.jwtauthentication.repo..*.*(..))")
	public void repositoryMethods() {
		// Pointcut for repository methods
	}

	@Before("repositoryMethods()")
	public void setDataSourceContext(JoinPoint joinPoint) {
		String methodName = joinPoint.getSignature().getName();
		// Set context based on method name convention
		if (methodName.startsWith("get") || methodName.startsWith("find") || methodName.startsWith("list")) {
			DbContextHolder.set(DbType.SLAVE);
		} else {
			DbContextHolder.set(DbType.MASTER);
		}
	}
}
