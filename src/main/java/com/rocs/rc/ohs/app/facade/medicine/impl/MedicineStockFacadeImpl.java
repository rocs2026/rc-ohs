package com.rocs.rc.ohs.app.facade.medicine.impl;

import com.rocs.rc.ohs.app.facade.medicine.MedicineStockFacade;
import com.rocs.rc.ohs.app.model.medicine.MedicineStock;
<<<<<<< HEAD
import com.rocs.rc.ohs.config.AppConfig;
import com.rocs.rc.ohs.data.dao.medicine.MedicineStockDao;
import com.rocs.rc.ohs.data.dao.medicine.impl.MedicineStockDaoImpl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
=======
import com.rocs.rc.ohs.data.dao.medicine.MedicineStockDao;
import com.rocs.rc.ohs.data.dao.medicine.impl.MedicineStockDaoImpl;

>>>>>>> fe875f96be092a6172e9939d1d2808a7d08c1c1f
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of MedicineStockFacade for managing medicine stock records.
 */
public class MedicineStockFacadeImpl implements MedicineStockFacade {

<<<<<<< HEAD



    private int getLowStockThreshold(){
            return Integer.parseInt(AppConfig.getProperty("medicine.stock.low.threshold"));
    }

=======
>>>>>>> fe875f96be092a6172e9939d1d2808a7d08c1c1f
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

<<<<<<< HEAD
    @Override
    public String getStockLevel(int quantity) {
        if (quantity <= getLowStockThreshold()) {
            return "LOW STOCK";
        }
        return "ENOUGH";
    }

    @Override
    public String getExpiryStatus(LocalDateTime expirationDate) {
       int EXPIRING_SOON_DAYS = 30;
       long daysUnitExpiration = ChronoUnit.DAYS.between(
               LocalDate.now(), expirationDate.toLocalDate());

       if (daysUnitExpiration < 0) {
           return "Expired";
       } else if (daysUnitExpiration <= EXPIRING_SOON_DAYS) {
           return "EXPIRY SOON";
       }
        return "NOT EXPIRED";
    }

=======
>>>>>>> fe875f96be092a6172e9939d1d2808a7d08c1c1f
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
<<<<<<< HEAD


=======
>>>>>>> fe875f96be092a6172e9939d1d2808a7d08c1c1f
}
