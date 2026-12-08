package org.example.facade;

import org.example.model.items.Item;
import org.example.model.Inventory;
import org.example.service.EquipmentService;
import org.example.service.InventoryService;
import org.example.service.ItemService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Samler inventarmenuens adgang til genstande, inventar og udstyr.
 * Facaden koordinerer services; hver service beholder sine egne regler.
 * Brugerinput og udskrift hører til i CLI.
 */
public class InventoryFacade {

    private final InventoryService inventoryService;
    private final ItemService itemService;
    private final EquipmentService equipmentService;

    /**
     * Modtager de services, som hører til den valgte karakter.
     * Genbrug karakterens EquipmentService, så udstyret bevares mellem menubesøg.
     */
    public InventoryFacade(InventoryService inventoryService,
                           ItemService itemService,
                           EquipmentService equipmentService) {
        this.inventoryService = inventoryService;
        this.itemService = itemService;
        this.equipmentService = equipmentService;
    }

    /**
     * Henter inventaret med dets indhold og grænser for vægt og pladser.
     */
    public Inventory getInventory() throws SQLException {
        return inventoryService.getInventory();
    }

    /**
     * Beder inventarservicen låse flere pladser op inden for den tilladte grænse.
     * Returnerer true, hvis pladserne blev låst op.
     */
    public boolean unlockSlots(int additionalSlots) throws SQLException {
        return inventoryService.unlockSlots(additionalSlots);
    }

    // =========================
    // INVENTORY
    // =========================

    /**
     * Henter inventarets genstande med ét listeelement for hvert eksemplar.
     */
    public List<Item> getInventoryItems() throws SQLException {
        return inventoryService.getInventoryItems();
    }

    /**
     * Beder inventarservicen tilføje antallet og returnerer, om det lykkedes inden for kapacitetsgrænserne.
     */
    public boolean addItem(int itemID, int quantity) throws SQLException {
        return inventoryService.addItem(itemID, quantity);
    }

    /**
     * Fjerner det ønskede antal og returnerer, om det lykkedes.
     * Hvis sidste eksemplar fjernes, fjernes genstanden også fra hænderne.
     */
    public boolean removeItem(int itemID, int quantity) throws SQLException {
        boolean removed = inventoryService.removeItem(itemID, quantity);

        if (removed && !inventoryService.validateItemExists(itemID)) {
            equipmentService.unequipItem(itemID);
        }

        return removed;
    }

    /**
     * Returnerer antallet af brugte pladser; en stabelbar genstandstype tæller som én plads.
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
     * Henter en genstand ud fra et positivt id; returnerer null, hvis den ikke findes.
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
     * Søger efter genstande på navn; en tom søgning giver alle genstande.
     */
    public List<Item> searchItems(String query) throws SQLException {
        return itemService.searchItems(query);
    }

    /**
     * Henter alle genstande og sorterer dem alfabetisk efter kategori uden at skelne mellem store og små bogstaver.
     */
    public List<Item> sortItemsByCategory() throws SQLException {
        return itemService.sortItemsByCategory();
    }

    /**
     * Henter alle genstande og sorterer dem alfabetisk efter navn uden at skelne mellem store og små bogstaver.
     */
    public List<Item> sortItemsByName() throws SQLException {
        return itemService.sortItemsByName();
    }

    /**
     * Henter alle genstande og sorterer dem fra laveste til højeste vægt.
     */
    public List<Item> sortItemsByWeight() throws SQLException {
        return itemService.sortItemsByWeight();
    }

    // =========================
    // EQUIPMENT
    // =========================

    /**
     * Finder genstanden og kontrollerer, at karakteren har den i inventaret.
     * Udstyrsservicen kontrollerer våbentypen og håndterer de berørte hænder.
     * En ugyldig handling giver en fejl, som CLI kan vise til brugeren.
     */
    public void equipWeapon(int itemID) throws SQLException {
        Item item = itemService.getItem(itemID);

        if (item == null) {
            throw new IllegalArgumentException("Item not found.");
        }

        if (!inventoryService.validateItemExists(itemID)) {
            throw new IllegalArgumentException("You do not have this item in your inventory.");
        }

        equipmentService.equipWeapon(item);
    }

    /**
     * Returnerer genstanden i den primære hånd eller null, hvis hånden er tom.
     */
    public Item getPrimaryHand() {
        return equipmentService.getPrimaryHand();
    }

    /**
     * Returnerer genstanden i den sekundære hånd eller null, hvis hånden er tom.
     */
    public Item getOffHand() {
        return equipmentService.getOffHand();
    }
}