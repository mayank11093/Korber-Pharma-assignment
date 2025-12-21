package com.koerber.inventory.dto;

import java.time.LocalDate;

public record BatchDto(Long batchId, Long quantity, LocalDate expiryDate) { }
