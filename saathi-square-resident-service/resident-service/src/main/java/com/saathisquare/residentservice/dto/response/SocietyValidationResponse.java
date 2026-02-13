package com.saathisquare.residentservice.dto.response;

import java.util.UUID;

public record SocietyValidationResponse(
        UUID societyId,
        String societyName,
        Boolean isValid
) {
}

