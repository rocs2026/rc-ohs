package com.rocs.rc.ohs.data.dao.additem;


import com.rocs.rc.ohs.app.model.medicine.MedicineStock;

/**
 * Defines the data access operations for adding items to the
 * clinic's medicine inventory.
 */
public interface AddItemDao {

    /**
     * Adds an item to the clinic's medicine inventory.
     * If the medicine of the item is not yet in the medicine list,
     * it is added to the list first. Both are saved in one transaction,
     * so nothing is saved if one of them fails.
     *
     * @param item The medicine stock to add. Its medicine and the perosnnel
     *             who adds it must be set.
     *
     * @return The saved {@link MedicineStock}, or null if saving failed.
     */
    MedicineStock addItem(MedicineStock item);
}
