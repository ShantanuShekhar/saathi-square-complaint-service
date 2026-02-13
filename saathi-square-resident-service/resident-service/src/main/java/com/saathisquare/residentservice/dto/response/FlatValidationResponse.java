package com.saathisquare.residentservice.dto.response;

import java.util.UUID;

public record FlatValidationResponse(
        UUID flatId,
        String flatNumber,
        UUID societyId,
        UUID floorId,
        Boolean isValid
) {
}

