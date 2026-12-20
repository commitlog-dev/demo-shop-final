package com.demo.order;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public record OrderSearchRequest(Long memberId, String status,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
}
