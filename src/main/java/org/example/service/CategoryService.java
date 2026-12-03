package org.example.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.example.model.Category;

/**
 * Stores product categories.
 */
public class CategoryService {

    private final Map<String, Category> categories;

    /**
     * Creates the service with no categories.
     */
    public CategoryService() {
        this.categories = new LinkedHashMap<>();
    }

    /**
     * Creates a new active category.
     *
     * @param name the category name
     * @return the new category
     * @throws IllegalArgumentException if the name is empty
     */
    public Category createCategory(String name) {
        Category category = new Category(name);
        categories.put(category.getId(), category);
        return category;
    }

    /**
     * Returns the categories customers can see.
     *
     * @return an unmodifiable list of active categories
     */
    public List<Category> listActiveCategories() {
        return categories.values().stream()
                .filter(Category::isActive)
                .toList();
    }

    /**
     * Returns an active category by id.
     *
     * @param categoryId the category id
     * @return the category
     * @throws IllegalArgumentException if no active category has this id
     */
    public Category getActiveCategory(String categoryId) {
        Category category = categories.get(categoryId);
        if (category == null || !category.isActive()) {
            throw new IllegalArgumentException("Category not found.");
        }
        return category;
    }
}
