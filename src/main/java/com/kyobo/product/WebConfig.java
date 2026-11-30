package com.kyobo.product;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// 11_04: 화면(https://dxxxx.cloudfront.net)과 API(https://내이름.duckdns.org)의 출처가 다르다
//   → 브라우저가 응답을 읽게 하려면 서버가 "이 화면 주소는 허용"이라고 답해야 한다 (9장 CORS)
@Configuration
public class WebConfig implements WebMvcConfigurer {

	// 허용할 화면 주소는 서버마다 다르다 → app.env의 APP_CORS_ALLOWED_ORIGINS (비어 있으면 아무 주소도 허용하지 않는다)
	@Value("${app.cors.allowed-origins:}")
	private String[] allowedOrigins;

	@Override
	public void addCorsMappings(CorsRegistry registry) {
		registry.addMapping("/product/**")
				.allowedOrigins(allowedOrigins)
				.allowedMethods("GET", "POST");
	}
}
