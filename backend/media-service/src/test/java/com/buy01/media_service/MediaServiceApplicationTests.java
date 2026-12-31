package com.buy01.media_service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import software.amazon.awssdk.services.s3.S3Client;

@SpringBootTest
@ActiveProfiles("test")
class MediaServiceApplicationTests {
	// Mockito handles bucket checks and policy writes without contacting RustFS.
	@MockitoBean
	private S3Client storage;

	// Verify that Spring starts with the test profile.
	@Test
	void contextLoads() {
	}


}
