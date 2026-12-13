package com.pe.products;

import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.boot.test.context.SpringBootTest;

@ActiveProfiles("test")
@SpringBootTest(properties = {
    "spring.cloud.config.enabled=false",
    "spring.kafka.listener.auto-startup=false"
})
class ProductsBankApplicationTests {

  @Test
  void contextLoads() {
  }

}
