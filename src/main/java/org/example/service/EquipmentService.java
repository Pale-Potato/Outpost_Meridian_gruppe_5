package org.example.service;

import org.example.model.items.HandType;
import org.example.model.items.Category;
import org.example.model.items.Item;
import org.example.repository.EquipmentRepository;

import java.sql.SQLException;
import java.util.Map;

public class EquipmentService {

    private final ItemService itemService;
    private final EquipmentRepository equipmentRepository;
    private final int characterID;

    /**
     * Knytter udstyrsservicen til en karakter og de opslag, der bruges til at hente og gemme
     * udstyr.
     */
    public EquipmentService(
            int characterID,
            ItemService itemService,
            EquipmentRepository equipmentRepository) {

        this.characterID = characterID;
        this.itemService = itemService;
        this.equipmentRepository = equipmentRepository;
    }

    /**
     * Kontrollerer, at genstanden findes i karakterens inventar og er et våben, før den
     * udstyres.
     */
    public void equipWeapon(int itemID, InventoryService inventoryService)
            throws SQLException {

        Item item = itemService.getItem(itemID);

        if (item == null) {
            throw new IllegalArgumentException("Item not found.");
        }

        if (!inventoryService.validateItemExists(itemID)) {
            throw new IllegalArgumentException(
                    "You do not have this item in your inventory."
            );
        }

        if (item.getCategory() != Category.WEAPONS) {
            throw new IllegalArgumentException("This item is not a weapon.");
        }

        equipItem(item);
    }

    /**
     * Fordeler udstyret mellem hænderne og gemmer begge valg. Et tohåndsvåben optager begge
     * hænder.
     */
    private void equipItem(Item item) throws SQLException {

        if (item.getHandType() == null) {
            throw new IllegalArgumentException(
                    "Item and HandType must have a value."
            );
        }

        Map<HandType, Item> equipment =
                equipmentRepository.getEquippedItems(characterID);

        Item primary = equipment.get(HandType.PRIMARY);
        Item offHand = equipment.get(HandType.OFF_HAND);

        switch (item.getHandType()) {

            case PRIMARY -> {

                if (primary != null
                        && primary.getHandType() == HandType.TWO_HANDED) {

                    offHand = null;
                }

                primary = item;
            }

            case OFF_HAND -> {

                if (primary != null
                        && primary.getHandType() == HandType.TWO_HANDED) {

                    primary = null;
                }

                offHand = item;
            }

            case TWO_HANDED -> {

                primary = item;
                offHand = item;
            }

            default -> throw new IllegalArgumentException(
                    "This item cannot be equipped."
            );
        }

        saveHand(HandType.PRIMARY, primary);
        saveHand(HandType.OFF_HAND, offHand);
    }

    /**
     * Gemmer håndens genstand i databasen eller rydder hånden, hvis genstanden er null.
     */
    private void saveHand(HandType handSlot, Item item)
            throws SQLException {

        if (item == null) {

            equipmentRepository.unequipItem(characterID, handSlot);

        } else {

            equipmentRepository.equipItem(
                    characterID,
                    handSlot,
                    item.getId()
            );
        }
    }

    /**
     * Fjerner genstanden fra karakterens hænder, hvis det sidste eksemplar er væk fra
     * inventaret.
     */
    public void unequipIfMissingFromInventory(
            int itemID,
            InventoryService inventoryService) throws SQLException {

        if (!inventoryService.validateItemExists(itemID)) {

            equipmentRepository.removeItemFromEquipment(
                    characterID,
                    itemID
            );
        }
    }

    /**
     * Returnerer genstanden i den primære hånd eller null, hvis hånden er tom.
     */
    public Item getPrimaryHand() throws SQLException {

        Map<HandType, Item> equipment =
                equipmentRepository.getEquippedItems(characterID);

        return equipment.get(HandType.PRIMARY);
    }

    /**
     * Returnerer genstanden i den sekundære hånd eller null, hvis hånden er tom.
     */
    public Item getOffHand() throws SQLException {

        Map<HandType, Item> equipment =
                equipmentRepository.getEquippedItems(characterID);

        return equipment.get(HandType.OFF_HAND);
    }
}