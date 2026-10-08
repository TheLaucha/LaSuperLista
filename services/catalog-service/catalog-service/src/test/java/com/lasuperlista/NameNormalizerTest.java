package com.lasuperlista;

import org.junit.jupiter.api.Test;
import com.lasuperlista.catalog.util.NameNormalizer;
import static org.assertj.core.api.Assertions.assertThat;

class NameNormalizerTest {
  @Test
  void normalizesAccentsAndCase() {
    assertThat(NameNormalizer.normalize("Cafè")).isEqualTo("cafe");
    assertThat(NameNormalizer.normalize("CAFÈ")).isEqualTo("cafe");
  }

  @Test
  void collapsesRepeatedSpaces(){
    assertThat(NameNormalizer.normalize("CaFé      Mólido")).isEqualTo("cafe molido");
  }

  @Test
  void trimsLeadingAndTrailingSpaces() {
    assertThat(NameNormalizer.normalize("   Café   ")).isEqualTo("cafe");
  }

}