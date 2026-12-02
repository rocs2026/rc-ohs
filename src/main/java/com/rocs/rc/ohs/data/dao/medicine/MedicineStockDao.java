package com.rocs.rc.ohs.data.dao.medicine;

import com.rocs.rc.ohs.app.model.medicine.MedicineStock;

import java.util.List;

/**
 * Defines database operations for medicine stock records.
 */
public interface MedicineStockDao {

    /**
     * Retrieves all medicine stock records.
     *
     * @return A list of medicine stock records.
     */
    List<MedicineStock> getAllMedicineStock();

    /**
     * Finds medicine stock records matching the given keyword.
     *
     * @param keyword The medicine name or category to search for.
     * @return A list of matching medicine stock records.
     */
    List<MedicineStock> searchMedicineStock(String keyword);

    /**
     * Calculates the remaining quantity of a medicine stock record.
     *
     * @param medicineStockId The ID of the medicine stock record.
     * @return The remaining stock quantity.
     */
    int getRemainingStock(String medicineStockId);
}
