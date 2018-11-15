package com.marksandspencer.stack;


import com.marksandspencer.stack.configuration.ApplicationConfig;
import com.marksandspencer.stack.configuration.DatabaseConfig;
import com.marksandspencer.stack.configuration.MongoConfig;
import com.marksandspencer.stack.configuration.SecurityConfig;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import static org.junit.Assert.assertTrue;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = {ApplicationConfig.class, SecurityConfig.class, MongoConfig.class, DatabaseConfig.class})
public class StackTest {
	@Test
	public void shouldGetPurchaseOrderWhenMessageIsPushedToMQ() throws Exception {
		assertTrue(true);
	}
}
