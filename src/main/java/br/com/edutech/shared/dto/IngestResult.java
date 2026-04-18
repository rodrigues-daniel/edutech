// shared/dto/IngestResult.java
package br.com.edutech.shared.dto;

import java.util.List;

public record IngestResult(
    int saved,
    int errors,
    List<String> messages
) {}