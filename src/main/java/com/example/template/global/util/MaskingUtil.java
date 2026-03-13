package com.example.template.global.util;

public final class MaskingUtil {
	private MaskingUtil() {} // 인스턴스화 방지

	public static String maskEmail(String email) {
		if (email == null || !email.contains("@")) {
			return "***";
		}

		int atIndex = email.indexOf("@");

		if (atIndex <= 2) {
			return "***" + email.substring(atIndex);
		}

		return email.substring(0, 2) + "***" + email.substring(atIndex);
	}

	public static String maskName(String name) {
		if (name == null || name.length() < 2) {
			return "*";
		}

		if (name.length() == 2) {
			return name.charAt(0) + "*";
		}

		return name.charAt(0) + "*" + name.charAt(name.length() - 1);
	}

}
