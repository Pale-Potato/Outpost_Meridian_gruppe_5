package org.example.facade;

import org.example.model.Character;
import org.example.model.items.Item;
import org.example.model.Inventory;
import org.example.repository.EquipmentRepository;
import org.example.service.CharacterService;
import org.example.service.EquipmentService;
import org.example.service.InventoryService;
import org.example.service.ItemService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InventoryFacade {

    private final CharacterService characterService;
    private final ItemService itemService;

    private final EquipmentRepository equipmentRepository =
            new EquipmentRepository();

    private final Map<Integer, EquipmentService> equipmentServices =
            new HashMap<>();

    private InventoryService inventoryService;
    private EquipmentService equipmentService;

    /**
     * Giver menuerne en fælles indgang til karaktervalg og håndtering af genstande.
     */
    public InventoryFacade(
            CharacterService characterService,
            ItemService itemService) {

        this.characterService = characterService;
        this.itemService = itemService;
    }

    // =========================
    // CHARACTERS
    // =========================

    /**
     * Henter de karakterer, som spilleren kan vælge i hovedmenuen.
     */
    public List<Character> getAllCharacters() throws SQLException {
        return characterService.getAllCharacters();
    }

    /**
     * Skifter til karakterens inventar og udstyrsservice. Hvis valget mislykkes, ryddes det
     * tidligere valg, og metoden returnerer false.
     */
    public boolean selectCharacter(int characterID) throws SQLException {

        Integer inventoryID =
                characterService.getInventoryIdForCharacter(characterID);

        if (inventoryID == null) {
            inventoryService = null;
            equipmentService = null;
            return false;
        }

        inventoryService = new InventoryService(inventoryID);

        equipmentService = equipmentServices.computeIfAbsent(
                characterID,
                id -> new EquipmentService(
                        id,
                        itemService,
                        equipmentRepository
                )
        );

        return true;
    }

    // =========================
    // INVENTORY
    // =========================

    /**
     * Henter den valgte karakters inventar med indhold og kapacitetsgrænser.
     */
    public Inventory getInventory() throws SQLException {
        return inventoryService.getInventory();
    }

    /**
     * Låser det ønskede antal ekstra pladser op, hvis antallet er positivt og maksimum ikke
     * overskrides.
     */
    public boolean unlockSlots(int additionalSlots) throws SQLException {
        return inventoryService.unlockSlots(additionalSlots);
    }

    /**
     * Henter inventarets genstande med ét listeelement pr. eksemplar.
     */
    public List<Item> getInventoryItems() throws SQLException {
        return inventoryService.getInventoryItems();
    }

    /**
     * Beder inventarservicen tilføje antallet og returnerer, om det lykkedes inden for
     * kapacitetsgrænserne.
     */
    public boolean addItem(int itemID, int quantity) throws SQLException {
        return inventoryService.addItem(itemID, quantity);
    }

    /**
     * Forsøger at fjerne det ønskede antal. Hvis det lykkes, kontrollerer udstyrsservicen, om
     * genstanden stadig må være udstyret.
     */
    public boolean removeItem(int itemID, int quantity) throws SQLException {

        boolean removed = inventoryService.removeItem(itemID, quantity);

        if (removed) {
            equipmentService.unequipIfMissingFromInventory(
                    itemID,
                    inventoryService
            );
        }

        return removed;
    }

    /**
     * Beregner, hvor mange pladser genstandene fylder, når der tages højde for
     * stabelstørrelsen.
     */
    public int getUsedSlots() throws SQLException {
        return inventoryService.getUsedSlots();
    }

    /**
     * Returnerer antallet af ledige pladser blandt de pladser, der er låst op.
     */
    public int getRemainingSlots() throws SQLException {
        return inventoryService.getRemainingSlots();
    }

    /**
     * Returnerer den samlede vægt af alle eksemplarer i inventaret.
     */
    public BigDecimal getCurrentWeight() throws SQLException {
        return inventoryService.getCurrentWeight();
    }

    // =========================
    // ITEMS
    // =========================

    /**
     * Henter en genstand ud fra et positivt id. Returnerer null, hvis den ikke findes.
     */
    public Item getItem(int itemID) throws SQLException {
        return itemService.getItem(itemID);
    }

    /**
     * Henter alle genstandstyper fra databasen.
     */
    public List<Item> getAllItems() throws SQLException {
        return itemService.getAllItems();
    }

    /**
     * Søger efter genstande på navn. En tom søgning giver alle genstande.
     */
    public List<Item> searchItems(String query) throws SQLException {
        return itemService.searchItems(query);
    }

    /**
     * Returnerer en kopi af listen sorteret alfabetisk efter kategori.
     */
    public List<Item> sortItemsByCategory(List<Item> items) {
        return itemService.sortItemsByCategory(items);
    }

    /**
     * Returnerer en kopi af listen sorteret alfabetisk efter navn.
     */
    public List<Item> sortItemsByName(List<Item> items) {
        return itemService.sortItemsByName(items);
    }

    /**
     * Returnerer en kopi af listen med de letteste genstande først.
     */
    public List<Item> sortItemsByWeight(List<Item> items) {
        return itemService.sortItemsByWeight(items);
    }

    // =========================
    // EQUIPMENT
    // =========================

    /**
     * Beder udstyrsservicen kontrollere og udstyre våbnet i den valgte karakters inventar.
     */
    public void equipWeapon(int itemID) throws SQLException {

        equipmentService.equipWeapon(itemID, inventoryService);
    }

    /**
     * Returnerer genstanden i den primære hånd eller null, hvis hånden er tom.
     */
    public Item getPrimaryHand() throws SQLException {
        return equipmentService.getPrimaryHand();
    }

    /**
     * Returnerer genstanden i den sekundære hånd eller null, hvis hånden er tom.
     */
    public Item getOffHand() throws SQLException {
        return equipmentService.getOffHand();
    }
}