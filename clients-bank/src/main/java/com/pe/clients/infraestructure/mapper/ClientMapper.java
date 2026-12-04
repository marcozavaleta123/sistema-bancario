package com.pe.clients.infraestructure.mapper;

import com.pe.clients.api.dto.ClientRequest;
import com.pe.clients.api.dto.ClientResponse;
import com.pe.clients.domain.model.Client;
import com.pe.clients.infraestructure.enums.TypeClientEnum;
import com.pe.clients.infraestructure.persistence.document.ClientDocument;

public class ClientMapper {
	
	public static Client documentToClient(ClientDocument document) {
		return Client.builder()
				.id(document.getId())
				.typeClient(document.getTypeClient().name())
				.dscTypeClient(document.getTypeClient().getValue())
				.numberDocument(document.getNumberDocument())
				.name(document.getName())
				.email(document.getEmail())
				.phone(document.getPhone())
				.build();
    }
	
	public static ClientDocument clientToDocument(Client client) {
		TypeClientEnum typeClient = client.getTypeClient().equals(TypeClientEnum.P.name()) ? TypeClientEnum.P : TypeClientEnum.E;
		return ClientDocument.builder()
				.typeClient(typeClient)
				.numberDocument(client.getNumberDocument())
				.name(client.getName())
				.email(client.getEmail())
				.phone(client.getPhone())
				.build();
    }
	
	public static Client requestToClient(ClientRequest request) {
		return Client.builder()
				.typeClient(request.getTypeClient())
				.numberDocument(request.getNumberDocument())
				.name(request.getName())
				.email(request.getEmail())
				.phone(request.getPhone())
				.build();
    }
	
	public static ClientResponse clientToResponse(Client client) {
		TypeClientEnum typeClient = client.getTypeClient().equals(TypeClientEnum.P.name()) ? TypeClientEnum.P : TypeClientEnum.E;
		return ClientResponse.builder()
				.id(client.getId())
				.typeClient(typeClient.name())
				.dscTypeClient(typeClient.getValue())
				.numberDocument(client.getNumberDocument())
				.name(client.getName())
				.email(client.getEmail())
				.phone(client.getPhone())
				.build();
	}

}
