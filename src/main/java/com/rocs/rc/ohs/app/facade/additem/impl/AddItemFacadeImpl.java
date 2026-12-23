package com.rocs.rc.ohs.app.facade.additem.impl;

import com.rocs.rc.ohs.app.facade.additem.AddItemFacade;
import com.rocs.rc.ohs.app.model.medicine.MedicineStock;
import com.rocs.rc.ohs.data.dao.additem.AddItemDao;
import com.rocs.rc.ohs.data.dao.additem.impl.AddItemDaoImpl;

import java.time.LocalDate;

/**
 * Implements add item operation to the clinic system.
 */
public class AddItemFacadeImpl implements AddItemFacade {

    /** The DAO of the items. */
    private final AddItemDao addItemDao;

    /**
     *  Creates a facade that uses default data access object.
     */
    public AddItemFacadeImpl() {
        this(new AddItemDaoImpl());
    }

    /**
     * Creates a facade that uses DAO.
     *
     * @param newAddItemDao The DAO of items.
     */
    public AddItemFacadeImpl(AddItemDao newAddItemDao) {
        this.addItemDao = newAddItemDao;
    }

    /**
     * Saves item in inventory, First checking everything,
     * and nothing is saved when required values are missing.
     *
     * @param item The given item to save.
     * @return The saved {@link MedicineStock}, it is null if
     * required value is missing, or it would not be saved.
     */
    @Override
    public MedicineStock addItem(MedicineStock item) {
        MedicineStock saved = null;
        try {
            validateItem(item);
            saved = addItemDao.addItem(item);
        } catch (IllegalArgumentException ex) {
            System.out.println("Adding item failed: " + ex.getMessage());
        }
        return saved;
    }

    /**
     * Checks the item has every value the database requires.
     *
     * @param item The item given to check.
     * @throws IllegalArgumentException If the given item is incomplete.
     */
    private void validateItem(MedicineStock item)
            throws IllegalArgumentException {
        if (item == null) {
            throw new IllegalArgumentException("Medicine stock is required");
        }

        if (item.getMedicine() == null
                || isBlank(item.getMedicine().getMedicineName())) {
            throw new IllegalArgumentException("Medicine name is still required.");
        }

        if (isBlank(item.getMedicine().getUnit())) {
            throw new IllegalArgumentException("Unit is required.");
        }

        if (item.getPersonnel() == null) {
            throw new IllegalArgumentException("Personnel isi required.");
        }

        if (item.getQuantityReceived() < 1) {
            throw new IllegalArgumentException(
                    "Quantity must be whole number of 1 or more.");
        }

        if (item.getExpirationDate() == null) {
            throw new IllegalArgumentException("Expiration date is required.");
        }

        if (!item.getExpirationDate().toLocalDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Expiration date must be after today.");
        }
    }

    /**
     * Tells whether a text is missing or is empty.
     *
     * @param text The text needed to be checked.
     * @return True if text is null or blank.
     */
    private boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
