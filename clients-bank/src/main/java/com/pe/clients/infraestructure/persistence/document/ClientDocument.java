package com.pe.clients.infraestructure.persistence.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.pe.clients.infraestructure.enums.TypeClientEnum;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
@Document(collection = "clients")
public class ClientDocument {

  @Id
  private String id;
  
  private TypeClientEnum typeClient;
  private String numberDocument;
  private String name;
  private String email;
  private String phone;

}

