package banking.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BankTransaction(long id, long accountId, String type, BigDecimal amount, LocalDateTime createdAt) { }
