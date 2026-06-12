package com.innovativeintelli.configurationmgmt.payload;

public class GlobalResponse {

	String message;

	Object data;

	public GlobalResponse() {
	}

	public GlobalResponse(String message, Object data) {
		this.message = message;
		this.data = data;
	}

	public static GlobalResponse success(String message, Object data) {
		return new GlobalResponse(message, data);
	}

	public static GlobalResponse success(String message) {
		return new GlobalResponse(message, null);
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public Object getData() {
		return data;
	}

	public void setData(Object data) {
		this.data = data;
	}

}
