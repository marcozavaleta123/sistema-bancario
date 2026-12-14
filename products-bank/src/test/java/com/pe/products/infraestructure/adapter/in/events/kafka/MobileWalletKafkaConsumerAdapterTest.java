package com.pe.products.infraestructure.adapter.in.events.kafka;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pe.products.domain.model.MobileWallet;
import com.pe.products.domain.port.in.ConsumeMobileWalletEventUseCase;
import com.pe.products.infraestructure.adapter.in.events.kafka.consumer.MobileWalletKafkaConsumerAdapter;
import com.pe.products.infraestructure.adapter.in.events.kafka.dto.MobileWalletKafkaReply;

import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

@ExtendWith(MockitoExtension.class)
class MobileWalletKafkaConsumerAdapterTest {

	@Spy
	private ObjectMapper objectMapper = JsonMapper.builder().build();

	@Mock
	private ConsumeMobileWalletEventUseCase useCase;

	@InjectMocks
	private MobileWalletKafkaConsumerAdapter adapter;

	@Captor
	private ArgumentCaptor<MobileWallet> walletCaptor;

	@Test
	void consumeRepliesSuccessAfterPersistingWallet() throws Exception {
		// Given
		String payload = """
				{"documentType":"DNI","accountNumber":null,"numberDocument":"12345678",
				 "cellular":"999111222","imei":"imei","email":"user@example.com"}
				""";
		when(useCase.consume(any(MobileWallet.class))).thenReturn(Mono.empty());

		// When
		String replyJson = adapter.consume(kafkaRecord(payload));
		MobileWalletKafkaReply reply = objectMapper.readValue(replyJson, MobileWalletKafkaReply.class);

		// Then
		verify(useCase).consume(walletCaptor.capture());
		assertTrue(reply.isRegistered());
		assertEquals("La billetera se registró correctamente", reply.getMessage());

		MobileWallet captured = walletCaptor.getValue();
		assertEquals("DNI", captured.getDocumentType());
		assertEquals("12345678", captured.getNumberDocument());
		assertEquals("999111222", captured.getCellular());
		assertEquals("imei", captured.getImei());
		assertEquals("user@example.com", captured.getEmail());
	}

	@Test
	void consumeRepliesFailureWhenWalletPersistenceFails() throws Exception {
		// Given
		String payload = """
				{"documentType":"DNI","numberDocument":"12345678","cellular":"999111222",
				 "imei":"imei","email":"user@example.com"}
				""";
		when(useCase.consume(any(MobileWallet.class)))
				.thenReturn(Mono.error(new IllegalStateException("MongoDB unavailable")));

		// When
		String replyJson = adapter.consume(kafkaRecord(payload));
		MobileWalletKafkaReply reply = objectMapper.readValue(replyJson, MobileWalletKafkaReply.class);

		// Then
		assertFalse(reply.isRegistered());
		assertEquals("No se pudo registrar la billetera en la base de datos", reply.getMessage());
	}

	private static ConsumerRecord<Long, String> kafkaRecord(String payload) {
		return new ConsumerRecord<>("topic-wallet", 0, 1L, 10L, payload);
	}
}
