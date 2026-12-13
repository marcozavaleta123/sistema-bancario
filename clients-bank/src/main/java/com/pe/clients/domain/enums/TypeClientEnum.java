package com.pe.clients.domain.enums;

import com.pe.clients.domain.exception.ModelException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum TypeClientEnum {

  P("PERSONAL"),
  E("EMPRESARIAL"),
  V("VIP"),
  PY("PYME");

  private final String value;

  public String getValue() {
    return value;
  }

  public static TypeClientEnum fromCode(String code) {
    try {
      return TypeClientEnum.valueOf(code);
    } catch (IllegalArgumentException | NullPointerException ex) {
      throw new ModelException("Tipo de cliente no permitido: " + code);
    }
  }

}
