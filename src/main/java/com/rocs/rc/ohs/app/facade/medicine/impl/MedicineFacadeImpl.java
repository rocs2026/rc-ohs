
package com.rocs.rc.ohs.app.facade.medicine.impl;

import com.rocs.rc.ohs.app.facade.medicine.MedicineFacade;
import com.rocs.rc.ohs.app.model.medicine.Medicine;
import com.rocs.rc.ohs.data.dao.medicine.MedicineDao;
import com.rocs.rc.ohs.data.dao.medicine.impl.MedicineDaoImpl;

import java.util.List;

/**
 * It is the implementation of the MedicineFacade interface.
 */
public class MedicineFacadeImpl implements MedicineFacade {

    private final MedicineDao medicineDao = new MedicineDaoImpl();

    @Override
    public List<Medicine> getAllMedicine() {
        return medicineDao.getAllMedicine();
    }

    @Override
    public Medicine getMedicineById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }

        return medicineDao.getMedicineById(id.trim());
    }

    @Override
    public List<Medicine> searchMedicine(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllMedicine();
        }

        return medicineDao.searchMedicine(keyword.trim());
    }
}
