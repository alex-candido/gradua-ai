package br.com.graduaai.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
	private final HttpStatus status;
	private final String code;
	private final transient Object[] args;

	public BusinessException(String code, Object... args) {
		this(HttpStatus.UNPROCESSABLE_CONTENT, code, args);
	}

	public BusinessException(HttpStatus status, String code, Object... args) {
		super(code);
		this.status = status;
		this.code = code;
		this.args = args;
	}

	public static BusinessException conflict(String code, Object... args) {
		return new BusinessException(HttpStatus.CONFLICT, code, args);
	}
}
