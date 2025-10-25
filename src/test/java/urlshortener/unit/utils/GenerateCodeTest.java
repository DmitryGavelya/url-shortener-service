package urlshortener.unit.utils;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static urlshortener.unit.utils.GenerateCode.generateCode;

public class GenerateCodeTest {
  private static final int length = 5;

  @Test
  void generateCodeShouldProduceUniqueCodes() {
    int iterations = 10_000;
    Set<String> generatedCodes = new HashSet<>();

    for (int i = 0; i < iterations; i++) {
      String code = generateCode(length);
      generatedCodes.add(code);
    }

    assertEquals(iterations, generatedCodes.size(),
        "Should generate unique codes for " + iterations + " iterations");
  }

  @Test
  void generateCodeShouldHaveCorrectLength() {
    String code = generateCode(length);
    assertEquals(length, code.length());
  }
}
