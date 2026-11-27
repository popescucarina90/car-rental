package ro.unibuc.carrental.dto;

import ro.unibuc.carrental.model.Extra;

import java.math.BigDecimal;

public record ExtraResponse(Long id, String name, BigDecimal pricePerDay) {

    public static ExtraResponse from(Extra extra) {
        return new ExtraResponse(extra.getId(), extra.getName(), extra.getPricePerDay());
    }
}
