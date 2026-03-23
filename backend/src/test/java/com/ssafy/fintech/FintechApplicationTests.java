package com.ssafy.fintech;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(properties = "spring.profiles.active=test")
class FintechApplicationTests {

	@MockitoBean
	RedisConnectionFactory redisConnectionFactory;

	@Test
	void contextLoads() {}

}
