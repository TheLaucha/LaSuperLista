package com.lasuperlista.catalog.util;

import java.text.Normalizer;

public final class NameNormalizer {
  private NameNormalizer() {
  }

  public static String normalize(String rawName) {
    if (rawName == null) {
      return null;
    }

    String trimmed = rawName.trim().replaceAll("\\s+", " ");

    String withoutAccents = Normalizer.normalize(trimmed, Normalizer.Form.NFD)
        .replaceAll("\\p{M}+", "");

    return withoutAccents.toLowerCase();
  }
}
