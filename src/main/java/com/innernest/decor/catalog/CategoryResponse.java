package com.innernest.decor.catalog;

public record CategoryResponse(String id, String name, String image, long productCount) {
  static CategoryResponse from(Category category, long productCount) {
    return new CategoryResponse(category.getSlug(), category.getName(), category.getImage(), productCount);
  }
}
