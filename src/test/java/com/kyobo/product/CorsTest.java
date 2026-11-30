package com.kyobo.product;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

// 11_04: 허용한 화면 주소(Origin)에만 Access-Control-Allow-Origin을 붙여 준다
@SpringBootTest(properties = "app.cors.allowed-origins=https://d111.cloudfront.net")
@AutoConfigureMockMvc
class CorsTest {

	static final String ALLOWED = "https://d111.cloudfront.net";

	@Autowired
	MockMvc mvc;

	@Test
	void 허용한_화면_주소는_응답에_허용_헤더가_붙는다() throws Exception {
		mvc.perform(get("/product").param("number", "2").header("Origin", ALLOWED))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", ALLOWED));
	}

	@Test
	void 다른_주소는_403() throws Exception {
		mvc.perform(get("/product/2/rating").header("Origin", "https://evil.example"))
				.andExpect(status().isForbidden())
				.andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
	}

	@Test
	void 리뷰_쓰기_전의_사전_요청_OPTIONS도_허용한다() throws Exception {
		mvc.perform(options("/product/2/reviews").header("Origin", ALLOWED)
				.header("Access-Control-Request-Method", "POST")
				.header("Access-Control-Request-Headers", "content-type"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", ALLOWED));
	}

	@Test
	void Origin이_없는_요청_curl은_그대로_답한다() throws Exception {
		mvc.perform(get("/product/2/rating"))
				.andExpect(status().isOk());
	}
}
