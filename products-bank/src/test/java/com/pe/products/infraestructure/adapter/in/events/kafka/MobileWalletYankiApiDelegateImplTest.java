package com.pe.products.infraestructure.adapter.in.events.kafka;

class MobileWalletYankiApiDelegateImplTest {
/**
	@Test
	void createWalletMapsRequestAndReturnsCreatedAfterDatabaseSave() {
		MobileWalletUseCase registerMobileWalletUseCase = mock(MobileWalletUseCase.class);
		WalletPaymentUseCase paymentUseCase = mock(WalletPaymentUseCase.class);
		MobileWalletYankiApiDelegateImpl delegate = new MobileWalletYankiApiDelegateImpl(
				registerMobileWalletUseCase, paymentUseCase);
		WalletRequest walletRequest = new WalletRequest("DNI", "12345678", "999111222", "imei", "user@example.com");
		when(registerMobileWalletUseCase.register(any(MobileWallet.class)))
				.thenReturn(Mono.just(new MobileWalletRegistrationResult(
						true, "La billetera se registró correctamente")));

		var response = delegate.createWallet(Mono.just(walletRequest), mock(ServerWebExchange.class)).block();
		ArgumentCaptor<MobileWallet> walletCaptor = ArgumentCaptor.forClass(MobileWallet.class);

		assertEquals(HttpStatus.CREATED, response.getStatusCode());
		assertEquals("La billetera se registró correctamente", response.getBody().getMessage());
		verify(registerMobileWalletUseCase).register(walletCaptor.capture());
		assertEquals("DNI", walletCaptor.getValue().getDocumentType());
		assertEquals("12345678", walletCaptor.getValue().getNumberDocument());
		assertEquals("999111222", walletCaptor.getValue().getCellular());
		assertEquals("imei", walletCaptor.getValue().getImei());
		assertEquals("user@example.com", walletCaptor.getValue().getEmail());
	}

	@Test
	void createWalletReturnsServerErrorWhenDatabaseSaveFails() {
		MobileWalletUseCase registerMobileWalletUseCase = mock(MobileWalletUseCase.class);
		WalletPaymentUseCase paymentUseCase = mock(WalletPaymentUseCase.class);
		MobileWalletYankiApiDelegateImpl delegate = new MobileWalletYankiApiDelegateImpl(
				registerMobileWalletUseCase, paymentUseCase);
		WalletRequest walletRequest = new WalletRequest("DNI", "12345678", "999111222", "imei", "user@example.com");
		when(registerMobileWalletUseCase.register(any(MobileWallet.class)))
				.thenReturn(Mono.just(new MobileWalletRegistrationResult(
						false, "No se pudo registrar la billetera en la base de datos")));

		var response = delegate.createWallet(Mono.just(walletRequest), mock(ServerWebExchange.class)).block();

		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
		assertEquals("No se pudo registrar la billetera en la base de datos", response.getBody().getMessage());
	}

	@Test
	void createWalletPropagatesKafkaFailure() {
		MobileWalletUseCase registerMobileWalletUseCase = mock(MobileWalletUseCase.class);
		WalletPaymentUseCase paymentUseCase = mock(WalletPaymentUseCase.class);
		MobileWalletYankiApiDelegateImpl delegate = new MobileWalletYankiApiDelegateImpl(
				registerMobileWalletUseCase, paymentUseCase);
		WalletRequest walletRequest = new WalletRequest("DNI", "12345678", "999111222", "imei", "user@example.com");
		when(registerMobileWalletUseCase.register(any(MobileWallet.class)))
				.thenReturn(Mono.error(new IllegalStateException("Kafka unavailable")));

		assertThrows(IllegalStateException.class,
				() -> delegate.createWallet(Mono.just(walletRequest), mock(ServerWebExchange.class)).block());
	}

	@Test
	void payWalletMapsRequestAndReturnsCreatedAfterDatabaseSave() {
		MobileWalletUseCase registerMobileWalletUseCase = mock(MobileWalletUseCase.class);
		WalletPaymentUseCase paymentUseCase = mock(WalletPaymentUseCase.class);
		MobileWalletYankiApiDelegateImpl delegate = new MobileWalletYankiApiDelegateImpl(
				registerMobileWalletUseCase, paymentUseCase);
		PayWalletRequest paymentRequest = new PayWalletRequest(
				"999111222", "888111222", new BigDecimal("25.50"), "transfer");
		when(paymentUseCase.register(any(MobileWalletPayment.class)))
				.thenReturn(Mono.just(new WalletPaymentResult(
						WalletPaymentResult.Status.SAVED, "El pago se registró correctamente")));

		var response = delegate.payWallet(Mono.just(paymentRequest), mock(ServerWebExchange.class)).block();
		ArgumentCaptor<MobileWalletPayment> paymentCaptor = ArgumentCaptor.forClass(MobileWalletPayment.class);

		assertEquals(HttpStatus.CREATED, response.getStatusCode());
		assertEquals("El pago se registró correctamente", response.getBody().getMessage());
		verify(paymentUseCase).register(paymentCaptor.capture());
		assertEquals("999111222", paymentCaptor.getValue().getCellular1());
		assertEquals("888111222", paymentCaptor.getValue().getCellular2());
		assertEquals(new BigDecimal("25.50"), paymentCaptor.getValue().getAmount());
		assertEquals("transfer", paymentCaptor.getValue().getDescription());
		assertNotNull(paymentCaptor.getValue().getDateRegister());
	}

	@Test
	void payWalletReturnsServerErrorWhenDatabaseSaveFails() {
		MobileWalletUseCase registerMobileWalletUseCase = mock(MobileWalletUseCase.class);
		WalletPaymentUseCase paymentUseCase = mock(WalletPaymentUseCase.class);
		MobileWalletYankiApiDelegateImpl delegate = new MobileWalletYankiApiDelegateImpl(
				registerMobileWalletUseCase, paymentUseCase);
		PayWalletRequest paymentRequest = new PayWalletRequest(
				"999111222", "888111222", new BigDecimal("25.50"), "transfer");
		when(paymentUseCase.register(any(MobileWalletPayment.class)))
				.thenReturn(Mono.just(new WalletPaymentResult(
						WalletPaymentResult.Status.PROCESSING_ERROR, "No se pudo registrar el pago")));

		var response = delegate.payWallet(Mono.just(paymentRequest), mock(ServerWebExchange.class)).block();

		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
		assertEquals("No se pudo registrar el pago", response.getBody().getMessage());
	}

	@Test
	void payWalletReturnsConflictWhenConsumerRejectsBusinessValidation() {
		MobileWalletUseCase registerMobileWalletUseCase = mock(MobileWalletUseCase.class);
		WalletPaymentUseCase paymentUseCase = mock(WalletPaymentUseCase.class);
		MobileWalletYankiApiDelegateImpl delegate = new MobileWalletYankiApiDelegateImpl(
				registerMobileWalletUseCase, paymentUseCase);
		PayWalletRequest paymentRequest = new PayWalletRequest(
				"999111222", "888111222", new BigDecimal("25.50"), "transfer");
		when(paymentUseCase.register(any(MobileWalletPayment.class)))
				.thenReturn(Mono.just(new WalletPaymentResult(
						WalletPaymentResult.Status.VALIDATION_ERROR, "El celular emisor no existe")));

		var response = delegate.payWallet(Mono.just(paymentRequest), mock(ServerWebExchange.class)).block();

		assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
		assertEquals("El celular emisor no existe", response.getBody().getMessage());
	}

	@Test
	void payWalletPropagatesBusinessValidationError() {
		MobileWalletUseCase registerMobileWalletUseCase = mock(MobileWalletUseCase.class);
		WalletPaymentUseCase paymentUseCase = mock(WalletPaymentUseCase.class);
		MobileWalletYankiApiDelegateImpl delegate = new MobileWalletYankiApiDelegateImpl(
				registerMobileWalletUseCase, paymentUseCase);
		PayWalletRequest paymentRequest = new PayWalletRequest(
				"999111222", "888111222", new BigDecimal("25.50"), "transfer");
		when(paymentUseCase.register(any(MobileWalletPayment.class)))
				.thenReturn(Mono.error(new AppException("El célular emisor no existe")));

		AppException exception = assertThrows(AppException.class,
				() -> delegate.payWallet(Mono.just(paymentRequest), mock(ServerWebExchange.class)).block());

		assertEquals("El célular emisor no existe", exception.getMessage());
	}**/
}
