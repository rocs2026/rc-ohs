package com.rocs.rc.ohs.app.facade.additem;

import com.rocs.rc.ohs.app.model.medicine.MedicineStock;

/**
 * The entry point, this is what the UI sees to add an item in inventory.
 */
public interface AddItemFacade {

    /**
     * Checks an item and adds to medicine inventory.
     * If medicine is not in list, it should be added first.
     *
     * @param item The medicine to add.
     * @return The saved {@link MedicineStock}, null if the required values
     *         is missing or it will not be saved.
     *         is missing, or it will not be saved.
     */
    MedicineStock addItem(MedicineStock item);
}
