package com.klu.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseRequest {

    @NotNull(message = "Group ID cannot be null")
    private Long groupId;

    @NotNull(message = "Paid by User ID cannot be null")
    private Long paidByUserId;

    @NotNull(message = "Amount cannot be null")
    private Double amount;
}
