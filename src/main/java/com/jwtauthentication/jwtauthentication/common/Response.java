package com.jwtauthentication.jwtauthentication.common;

import lombok.Getter;
import lombok.Setter;

/**
 * 
 *
 * 
 * This is the generic class that returns as a API response
 * 
 * @author Narendar Madduru
 */
@Getter
@Setter
public class Response<T> {
	/**
	 * Status represents the Success(1) and Failure(2) and any other
	 */
	private Integer status;

	/**
	 * Message represents the respective message as a response
	 */
	private String message;

	/**
	 * Message represents the respective object as a response
	 */
	private T data;

	/**
	 * Sets the status
	 * 
	 * @param status a number containing Success(1) and Failure(2) and any other
	 */
	public Response<T> withStatus(Integer status) {
		this.status = status;
		return this;
	}

	/**
	 * Sets the respective message string
	 * 
	 * @param message A String value that to be part of response
	 */
	public Response<T> withMessage(String message) {
		this.message = message;
		return this;
	}

	/**
	 * Sets the respective Object
	 * 
	 * @param <T> data object Object value that to be part of response
	 */
	public Response<T> withData(T data) {
		this.data = data;
		return this;
	}

}
