package com.fooddonation.dto;

import jakarta.validation.constraints.Size;

// PB-11: what the charity sends when requesting a donation (the note is optional)
public record RequestDto(
        @Size(max = 500, message = "The note must be 500 characters or less") String note
) {
}
