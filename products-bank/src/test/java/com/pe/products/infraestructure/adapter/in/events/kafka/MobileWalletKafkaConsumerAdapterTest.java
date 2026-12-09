package com.pe.products.infraestructure.adapter.in.events.kafka;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;

import com.pe.products.domain.model.MobileWallet;
import com.pe.products.domain.port.in.ConsumeMobileWalletEventUseCase;
import com.pe.products.infraestructure.adapter.in.events.kafka.consumer.MobileWalletKafkaConsumerAdapter;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.MobileWalletKafkaReply;

import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

class MobileWalletKafkaConsumerAdapterTest {

	@Test
	void consumeRepliesSuccessAfterPersistingWallet() throws Exception {
		ConsumeMobileWalletEventUseCase useCase = mock(ConsumeMobileWalletEventUseCase.class);
		ObjectMapper objectMapper = JsonMapper.builder().build();
		MobileWalletKafkaConsumerAdapter adapter = new MobileWalletKafkaConsumerAdapter(objectMapper, useCase);
		String payload = """
				{"documentType":"DNI","accountNumber":null,"numberDocument":"12345678",
				 "cellular":"999111222","imei":"imei","email":"user@example.com"}
				""";
		ConsumerRecord<Long, String> record = new ConsumerRecord<>("topic-wallet", 0, 1L, 10L, payload);
		when(useCase.consume(any(MobileWallet.class))).thenReturn(Mono.empty());

		String replyJson = adapter.consume(record);
		MobileWalletKafkaReply reply = objectMapper.readValue(replyJson, MobileWalletKafkaReply.class);

		var walletCaptor = org.mockito.ArgumentCaptor.forClass(MobileWallet.class);
		verify(useCase).consume(walletCaptor.capture());
		assertTrue(reply.isRegistered());
		assertEquals("La billetera se registró correctamente", reply.getMessage());
		assertEquals("DNI", walletCaptor.getValue().getDocumentType());
		assertEquals("12345678", walletCaptor.getValue().getNumberDocument());
		assertEquals("999111222", walletCaptor.getValue().getCellular());
		assertEquals("imei", walletCaptor.getValue().getImei());
		assertEquals("user@example.com", walletCaptor.getValue().getEmail());
	}

	@Test
	void consumeRepliesFailureWhenWalletPersistenceFails() throws Exception {
		ConsumeMobileWalletEventUseCase useCase = mock(ConsumeMobileWalletEventUseCase.class);
		ObjectMapper objectMapper = JsonMapper.builder().build();
		MobileWalletKafkaConsumerAdapter adapter = new MobileWalletKafkaConsumerAdapter(objectMapper, useCase);
		String payload = """
				{"documentType":"DNI","numberDocument":"12345678","cellular":"999111222",
				 "imei":"imei","email":"user@example.com"}
				""";
		ConsumerRecord<Long, String> record = new ConsumerRecord<>("topic-wallet", 0, 1L, 10L, payload);
		when(useCase.consume(any(MobileWallet.class)))
				.thenReturn(Mono.error(new IllegalStateException("MongoDB unavailable")));

		String replyJson = adapter.consume(record);
		MobileWalletKafkaReply reply = objectMapper.readValue(replyJson, MobileWalletKafkaReply.class);

		assertFalse(reply.isRegistered());
		assertEquals("No se pudo registrar la billetera en la base de datos", reply.getMessage());
	}
}
