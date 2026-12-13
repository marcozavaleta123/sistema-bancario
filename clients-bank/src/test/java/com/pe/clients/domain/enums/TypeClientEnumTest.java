package com.pe.clients.domain.enums;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.pe.clients.domain.exception.ModelException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TypeClientEnumTest {

  @ParameterizedTest
  @CsvSource({"P, PERSONAL", "E, EMPRESARIAL", "V, VIP", "PY, PYME"})
  void fromCodeReturnsTypeForValidCode(String code, String value) {
    TypeClientEnum type = TypeClientEnum.fromCode(code);

    assertThat(type.name()).isEqualTo(code);
    assertThat(type.getValue()).isEqualTo(value);
  }

  @Test
  void fromCodeThrowsForInvalidCode() {
    assertThatThrownBy(() -> TypeClientEnum.fromCode("X"))
        .isInstanceOf(ModelException.class)
        .hasMessage("Tipo de cliente no permitido: X");
  }

  @Test
  void fromCodeThrowsForNullCode() {
    assertThatThrownBy(() -> TypeClientEnum.fromCode(null))
        .isInstanceOf(ModelException.class)
        .hasMessage("Tipo de cliente no permitido: null");
  }

}
