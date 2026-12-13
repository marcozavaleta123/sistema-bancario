package com.pe.products.infraestructure.adapter.out.external.bank;

import com.pe.products.application.exception.AppException;

/**
 * Error de negocio (HTTP 404): el cliente no existe.
 * Se ignora en el circuit breaker para que no cuente como fallo del servicio remoto.
 */
public class ClientBankNotFoundException extends AppException {

	public ClientBankNotFoundException(String numberDocument) {
		super("El cliente con número de documento : " + numberDocument
				+ " no se encuentra registrado en el sistema bancario");
	}

}
