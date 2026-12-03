package com.pe.products.infraestructure.adapter.out.external.bank.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientBankDto {

  private String id;
  private String typeClient;
  private String numberDocument;
  private String name;
  private String email;
  private String phone;

}

