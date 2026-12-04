package com.pe.clients.domain.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class Client {

  private String id;
  private String typeClient;
  private String dscTypeClient;
  private String numberDocument;
  private String name;
  private String email;
  private String phone;

}

