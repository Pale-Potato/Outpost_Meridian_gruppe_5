
package org.example.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.example.model.items.Category;
import org.example.model.items.HandType;
import org.example.model.items.Item;
import org.example.repository.ItemRepository;

public class ItemService {

    private final ItemRepository repository;

    public ItemService(ItemRepository repository) {
        this.repository = repository;
    }

    public void createItem(String name, BigDecimal weight, Category category, HandType handType) throws SQLException {
        validateItem(name, weight, category, handType);
        Item item = new Item(name, weight, category, handType);
        repository.createItem(item);
    }

    public Item getItem(int id) throws SQLException {
        validateId(id);
        return repository.getItemById(id);
    }

    public List<Item> getAllItems() throws SQLException {
        return repository.getAllItems();
    }

    public void updateItem(int id, String name, BigDecimal weight, Category category, HandType handType) throws SQLException {
        validateId(id);
        validateItem(name, weight, category, handType);
        Item item = new Item(name, weight, category, handType);
        repository.updateItem(id, item);
    }

    public void deleteItem(int id) throws SQLException {
        validateId(id);
        repository.deleteItem(id);
    }

    public List<Item> searchItems(String query) throws SQLException {
        if (query == null || query.isBlank()) {
            return getAllItems();
        }
        return repository.getItemByName(query);
    }

    public List<Item> getItemByCategory(Category category) throws SQLException {
        if (category == null) {
            throw new IllegalArgumentException("Please select a category.");
        }
        return repository.getItemByCategory(category);
    }

    // Sort by category using Bubble Sort
    public List<Item> sortItemsByCategory(List<Item> items) {
        return bubbleSort(items,
                Comparator.comparing(
                        (Item item) -> item.getCategory().name(),
                        String.CASE_INSENSITIVE_ORDER
                )
        );
    }

    // Sort by name using Bubble Sort
    public List<Item> sortItemsByName(List<Item> items) {
        return bubbleSort(items,
                Comparator.comparing(
                        Item::getName,
                        String.CASE_INSENSITIVE_ORDER
                )
        );
    }

    // Sort by weight using Bubble Sort
    public List<Item> sortItemsByWeight(List<Item> items) {
        return bubbleSort(items,
                Comparator.comparing(item ->
                        item.getWeight().multiply(
                                BigDecimal.valueOf(
                                        Math.min(5, items.stream()
                                                .filter(i -> i.getId() == item.getId())
                                                .count())
                                )
                        )
                )
        );
    }

    // Bubble Sort algorithm
    private List<Item> bubbleSort(
            List<Item> items,
            Comparator<Item> comparator) {

        List<Item> sortedItems = new ArrayList<>(items);
        int n = sortedItems.size();

        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {

                if (comparator.compare(
                        sortedItems.get(j),
                        sortedItems.get(j + 1)) > 0) {

                    Item temp = sortedItems.get(j);

                    sortedItems.set(j, sortedItems.get(j + 1));
                    sortedItems.set(j + 1, temp);
                }
            }
        }

        return sortedItems;
    }

    private void validateId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be positive");
        }
    }

    public void validateItem(String name, BigDecimal weight, Category category, HandType handType) {
        if (name == null || name.isBlank() || name.length() > 120) {
            throw new IllegalArgumentException("Name must be 1-120 characters");
        }
        if (weight == null || weight.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Weight must be provided and cannot be negative");
        }
        if (category == null) {
            throw new IllegalArgumentException("Item must have a category");
        }
        if (handType == null) {
            throw new IllegalArgumentException("Item must have a handtype");
        }
    }
}
