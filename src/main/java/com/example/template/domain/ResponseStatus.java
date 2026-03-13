package com.example.template.domain;

public enum ResponseStatus {
	SUCCESS("success"),
	FAILURE("failure"),
	ERROR("error");

	private final String value;

	ResponseStatus(String value) {
		this.value = value;
	}

	public String value() {
		return  value;
	}
}
