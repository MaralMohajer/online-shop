package org.example.model;

import java.util.UUID;

/**
 * A product category. Products point to their category; the category does not keep a list
 * of its products.
 */
public class Category {

    private final String id;
    private String name;
    private boolean active;

    /**
     * Creates an active category.
     *
     * @param name the category name
     * @throws IllegalArgumentException if the name is empty
     */
    public Category(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Category name must not be empty.");
        }
        this.id = UUID.randomUUID().toString();
        this.name = name.trim();
        this.active = true;
    }

    /**
     * Deactivates the category so that customers no longer see it.
     */
    public void deactivate() {
        this.active = false;
    }

    /**
     * Tells whether the category is visible to customers.
     *
     * @return true if active
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Returns the category id.
     *
     * @return the id
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the category name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }
}
