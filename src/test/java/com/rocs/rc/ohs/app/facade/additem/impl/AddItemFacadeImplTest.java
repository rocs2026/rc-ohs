package com.rocs.rc.ohs.app.facade.additem.impl;

import com.rocs.rc.ohs.app.model.medicine.Medicine;
import com.rocs.rc.ohs.app.model.medicine.MedicineCategory;
import com.rocs.rc.ohs.app.model.medicine.MedicineStock;
import com.rocs.rc.ohs.app.model.personnel.Personnel;
import com.rocs.rc.ohs.data.dao.additem.AddItemDao;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

/**
 * Tests the {@link AddItemFacadeImpl} class.
 */
class AddItemFacadeImplTest {

    /** DAO mock used by the given facade being tested. */
    private final AddItemDao dao = mock(AddItemDao.class);

    /** Facade being tested. */
    private final AddItemFacadeImpl facade = new AddItemFacadeImpl(dao);

    /**
     * Creates the medicine stock that passes all checks.
     *
     * @return That returns a valid medicine stock.
     */
    private MedicineStock validItem() {
//        MedicineCategory category = new MedicineCategory();
//        category.setCategoryName("Analgesic");

        Medicine medicine = new Medicine();
        medicine.setMedicineName("Paracetamol");
//        medicine.setCategory(category);
        medicine.setUnit("tablet");

//        Personnel personnel = new Personnel();
//        personnel.setId("personnel-1");

        MedicineStock item = new MedicineStock();
        item.setMedicine(medicine);
        item.setPersonnel(new Personnel());
//        item.setBatchNumber("B-001");
        item.setQuantityReceived(100);
        item.setExpirationDate(LocalDateTime.now().plusYears(1));
        return item;
    }

    /**
     * Checks if the facade returns null for item, then prints
     * the message but not calls the DAO.
     *
     * @param item The item to add.
     */
    private void assertRejected(MedicineStock item) {
        assertNull(facade.addItem(item));
        verify(dao, never()).addItem(any());
    }

    //Once everything is valid, the saved items will come back.
    @Test
    void addItemReturnsTheSavedItemWhenValid() {
        MedicineStock item = validItem();
        doReturn(item).when(dao).addItem(item);

        assertSame(item, facade.addItem(item));
        verify(dao).addItem(item);
    }

    //When DAO can't be saved, it returns null.
    @Test
    void addItemReturnsNullWhenDaoDoesNotSave() {
        MedicineStock item = validItem();
        doReturn(null).when(dao).addItem(item);

        assertNull(facade.addItem(item));
        verify(dao).addItem(item);
    }

    //No item given
    @Test
    void addItemRejectsNullItem() {
        assertRejected(null);
    }

    //No medicine given, or medicine name is null or empty.
    @Test
    void addItemRejectsMissingMedicineName() {
        MedicineStock noMedicine = validItem();
        noMedicine.setMedicine(null);
        assertRejected(noMedicine);

        MedicineStock nullName = validItem();
        nullName.getMedicine().setMedicineName(null);
        assertRejected(nullName);

        MedicineStock blankName = validItem();
        blankName.getMedicine().setMedicineName(" ");
        assertRejected(blankName);
    }

    //Empty unit or blank value
    @Test
    void addItemRejectsMissingUnit() {
        MedicineStock nullUnit = validItem();
        nullUnit.getMedicine().setUnit(null);
        assertRejected(nullUnit);

        MedicineStock blackUnit = validItem();
        blackUnit.getMedicine().setUnit(" ");
        assertRejected(blackUnit);
    }

    //Missing personnel;
    @Test
    void addItemRejectsMissingPersonnel() {
        MedicineStock item = validItem();
        item.setPersonnel(null);
        assertRejected(item);
    }

    //When the quantity is less than given
    @Test
    void addItemRejectsQuantityBelowOne() {
        MedicineStock zero = validItem();
        zero.setQuantityReceived(0);
        assertRejected(zero);

        MedicineStock negative = validItem();
        negative.setQuantityReceived(-5);
        assertRejected(negative);
    }

    //When there's no expiration date given.
    @Test
    void addItemRejectsMissingExpirationDate() {
        MedicineStock item = validItem();
        item.setExpirationDate(null);
        assertRejected(item);
    }

    //Expiration date is today or already past.
    @Test
    void addItemRejectsExpirationDateThatIsNotAfterToday() {
        MedicineStock past = validItem();
        past.setExpirationDate(LocalDateTime.now().minusDays(1));
        assertRejected(past);

        MedicineStock today = validItem();
        today.setExpirationDate(LocalDateTime.now().minusDays(1));
        assertRejected(today);
    }
}
