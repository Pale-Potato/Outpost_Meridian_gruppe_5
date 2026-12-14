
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

    /**
     * Opretter en service, der bruger det angivne repository til at læse og gemme genstande.
     */
    public ItemService(ItemRepository repository) {
        this.repository = repository;
    }

    /**
     * Kontrollerer oplysningerne og gemmer en ny genstand i databasen.
     */
    public void createItem(String name, BigDecimal weight, Category category, HandType handType) throws SQLException {
        validateItem(name, weight, category, handType);
        Item item = new Item(name, weight, category, handType);
        repository.createItem(item);
    }

    /**
     * Henter en genstand ud fra et positivt id. Returnerer null, hvis den ikke findes.
     */
    public Item getItem(int id) throws SQLException {
        validateId(id);
        return repository.getItemById(id);
    }

    /**
     * Henter alle genstandstyper fra databasen.
     */
    public List<Item> getAllItems() throws SQLException {
        return repository.getAllItems();
    }

    /**
     * Kontrollerer id og oplysninger, før genstanden opdateres i databasen.
     */
    public void updateItem(int id, String name, BigDecimal weight, Category category, HandType handType) throws SQLException {
        validateId(id);
        validateItem(name, weight, category, handType);
        Item item = new Item(name, weight, category, handType);
        repository.updateItem(id, item);
    }

    /**
     * Kontrollerer, at id er positivt, og beder databasen slette genstanden.
     */
    public void deleteItem(int id) throws SQLException {
        validateId(id);
        repository.deleteItem(id);
    }

    /**
     * Søger efter genstande på navn. En tom søgning giver alle genstande.
     */
    public List<Item> searchItems(String query) throws SQLException {
        if (query == null || query.isBlank()) {
            return getAllItems();
        }
        return repository.getItemByName(query);
    }

    /**
     * Henter alle genstande i den valgte kategori.
     */
    public List<Item> getItemByCategory(Category category) throws SQLException {
        if (category == null) {
            throw new IllegalArgumentException("Please select a category.");
        }
        return repository.getItemByCategory(category);
    }

    /**
     * Returnerer en kopi af listen sorteret alfabetisk efter kategori.
     */
    public List<Item> sortItemsByCategory(List<Item> items) {
        return bubbleSort(items,
                Comparator.comparing(
                        (Item item) -> item.getCategory().name(),
                        String.CASE_INSENSITIVE_ORDER
                )
        );
    }

    /**
     * Returnerer en kopi af listen sorteret alfabetisk efter navn.
     */
    public List<Item> sortItemsByName(List<Item> items) {
        return bubbleSort(items,
                Comparator.comparing(
                        Item::getName,
                        String.CASE_INSENSITIVE_ORDER
                )
        );
    }

    /**
     * Returnerer en kopi af listen med de letteste genstande først.
     */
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

    /**
     * Sorterer en kopi af listen med bubble sort. Bytter naboer, når de står forkert i
     * forhold til det valgte sorteringskriterium.
     */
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

    /**
     * Afviser et id, der er nul eller negativt.
     */
    private void validateId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be positive");
        }
    }

    /**
     * Kaster en fejl ved ugyldigt navn, negativ vægt eller manglende kategori eller håndtype.
     */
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
