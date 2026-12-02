
package com.rocs.rc.ohs.app.facade.medicine.impl;

import com.rocs.rc.ohs.app.facade.medicine.MedicineStockFacade;
import com.rocs.rc.ohs.app.model.medicine.MedicineStock;
import com.rocs.rc.ohs.data.dao.medicine.MedicineStockDao;
import com.rocs.rc.ohs.data.dao.medicine.impl.MedicineStockDaoImpl;

import java.util.List;

/**
 * Implementation of MedicineStockFacade for managing medicine stock records.
 */
public class MedicineStockFacadeImpl implements MedicineStockFacade {

    /**
     * The data access object for medicine stock records.
     */
    private final MedicineStockDao medicineStockDao;

    /**
     * Constructs a new MedicineStockFacadeImpl and initializes the DAO.
     */
    public MedicineStockFacadeImpl() {
        this.medicineStockDao = new MedicineStockDaoImpl();
    }

    /**
     * Constructs a new MedicineStockFacadeImpl with a specified DAO.
     *
     * @param dao the medicine stock DAO
     */
    public MedicineStockFacadeImpl(MedicineStockDao dao) {
        this.medicineStockDao = dao;
    }

    /**
     * Retrieves all medicine stock records.
     *
     * @return a list of all medicine stock records
     */
    @Override
    public List<MedicineStock> getAllStock() {
        return medicineStockDao.getAllMedicineStock();
    }

    /**
     * Searches medicine stock records using a keyword.
     * Returns all records if the keyword is blank.
     *
     * @param keyword the medicine name or category keyword
     * @return a list of matching medicine stock records
     */
    @Override
    public List<MedicineStock> searchStock(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllStock();
        }

        return medicineStockDao.searchMedicineStock(keyword.trim());
    }

    /**
     * Retrieves the remaining quantity of a medicine stock.
     *
     * @param medicineStockId the ID of the medicine stock
     * @return the remaining quantity of the medicine stock
     */
    @Override
    public int getRemainingStock(String medicineStockId) {
        return medicineStockDao.getRemainingStock(medicineStockId);
    }
}
