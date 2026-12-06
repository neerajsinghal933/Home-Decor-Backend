package com.innernest.decor.catalog;

import java.math.BigDecimal;

public record ProductSizeVariantInput(String size, BigDecimal price, BigDecimal compareAtPrice) {
}
