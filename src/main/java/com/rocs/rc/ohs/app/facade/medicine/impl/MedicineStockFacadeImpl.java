package com.rocs.rc.ohs.app.facade.medicine.impl;

import com.rocs.rc.ohs.app.facade.medicine.MedicineStockFacade;
import com.rocs.rc.ohs.app.model.medicine.MedicineStock;
import com.rocs.rc.ohs.data.dao.medicine.MedicineStockDao;
import com.rocs.rc.ohs.data.dao.medicine.impl.MedicineStockDaoImpl;

import java.util.ArrayList;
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
     * Retrieves all medicine stock records with a quantity greater than zero.
     *
     * @return a list of all available medicine stock records
     */
    @Override
    public List<MedicineStock> getAllStock() {
        return filterAvailable(medicineStockDao.getAllMedicineStock());
    }

    /**
     * Searches medicine stock records by medicine name and keeps only
     * those with a quantity greater than zero.
     * Returns all available records if the keyword is blank.
     *
     * @param keyword the medicine name keyword
     * @return a list of matching available medicine stock records
     */
    @Override
    public List<MedicineStock> searchStock(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllStock();
        }

        return filterAvailable(
                medicineStockDao.searchMedicineStock(keyword.trim()));
    }

    /**
     * Keeps only the stock records with a quantity greater than zero.
     *
     * @param stocks the stock records to filter
     * @return the stock records that still have available quantity
     */
    private List<MedicineStock> filterAvailable(List<MedicineStock> stocks) {
        List<MedicineStock> available = new ArrayList<>();

        for (MedicineStock stock : stocks) {
            if (stock.getQuantityReceived() > 0) {
                available.add(stock);
            }
        }

        return available;
    }
}
