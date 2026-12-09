package br.com.graduaai.service.support;

public class DatasetNotFoundException extends RuntimeException {
	public DatasetNotFoundException(String message) {
		super(message);
	}
}
