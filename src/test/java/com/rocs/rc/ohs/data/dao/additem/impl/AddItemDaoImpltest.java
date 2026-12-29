package com.rocs.rc.ohs.data.dao.additem.impl;

import com.rocs.rc.ohs.app.model.medicine.Medicine;
import com.rocs.rc.ohs.app.model.medicine.MedicineCategory;
import com.rocs.rc.ohs.app.model.medicine.MedicineStock;
import com.rocs.rc.ohs.app.model.personnel.Personnel;
import com.rocs.rc.ohs.data.connection.ConnectionHelper;
import com.rocs.rc.ohs.data.utils.QueryConstants;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests the {@link AddItemDaoImpl} class
 * */
class AddItemDaoImplTest {

    /** DAI instance being testes. */
    private final AddItemDaoImpl dao = new AddItemDaoImpl();

    /**
     * Creates medicine stock with new medicine with no IDs yet.
     *
     * @return The medicine stock to add.
     */
    private MedicineStock newItem() {
        MedicineCategory category = new MedicineCategory();
        category.setCategoryName("Analgesic");

        Medicine medicine = new Medicine();
        medicine.setMedicineName("Paracetamol");
        medicine.setCategory(category);
        medicine.setUnit("tablet");

        Personnel personnel = new Personnel();
        personnel.setId("personnel-1");

        MedicineStock item = new MedicineStock();
        item.setMedicine(medicine);
        item.setPersonnel(personnel);
        item.setBatchNumber("B-001");
        item.setQuantityReceived(100);
        item.setExpirationDate(LocalDateTime.now().plusYears(1));
        return item;
    }

    /**
     * Creates prepared statement mock for given query
     * and links to the given connection.
     *
     * @param connection The connection that should return the statement.
     * @param query The query the statement is calling for.
     * @return The mocked prepared statement.
     * @throws SQLException if the connection fails.
     */
    private PreparedStatement mockStatement(Connection connection,
                                            String query)
            throws SQLException {
        PreparedStatement statement = mock(PreparedStatement.class);
        when(connection.prepareStatement(query)).thenReturn(statement);
        return statement;
    }

    /**
     *  Mocks the medicine lookup so it finds the given medicine ID,
     *  or finds nothing of ID is null.
     *
     * @param connection The connection that should return the lookup.
     * @param medicineId The listed medicine ID, null if not on the list.
     * @throws SQLException if stubbing lookup fails.
     */
    private void mockMedicineLookup(Connection connection, String medicineId)
            throws SQLException {
        PreparedStatement find = mockStatement(connection,
                QueryConstants.FIND_MEDICINE_BY_NAME_STATEMENT);
        ResultSet found = mock(ResultSet.class);
        when(find.executeQuery()).thenReturn(found);
        when(found.next()).thenReturn(medicineId != null);
        when(found.getString(1)).thenReturn(medicineId);
    }

    /**
     * Mocks the static ConnectionHelper to return the given connection.
     * Always use with try-with-resource block so static mock is closed
     * at end of the test.
     *
     * @param connection The connection that the ConnectionHelper should return.
     * @return The static mock, must be closed at the end of the test.
     */
    private MockedStatic<ConnectionHelper> mockConnectionHelper(
            Connection connection) {
        MockedStatic<ConnectionHelper> helper = mockStatic(ConnectionHelper.class);
        helper.when(ConnectionHelper::getConnection).thenReturn(connection);
        return helper;
    }

    //For missing item, medicine, personnel or expiration date.
    @Test
    void addItemThrowsWithoutConnectingWhenValuesAreMissing() {
        Connection connection = mock(Connection.class);
        MedicineStock noMedicine = newItem();
        noMedicine.setMedicine(null);
        MedicineStock noPersonnel = newItem();
        noPersonnel.setPersonnel(null);
        MedicineStock noExpiration = newItem();
        noExpiration.setExpirationDate(null);

        try (MockedStatic<ConnectionHelper> helper = mockConnectionHelper(connection)) {
            assertThrows(IllegalArgumentException.class,
                    () -> dao.addItem(null));
            assertThrows(IllegalArgumentException.class,
                    () -> dao.addItem(noMedicine));
            assertThrows(IllegalArgumentException.class,
                    () -> dao.addItem(noPersonnel));
            assertThrows(IllegalArgumentException.class,
                    () -> dao.addItem(noExpiration));

            helper.verify(ConnectionHelper::getConnection, never());
        }
    }

    //If medicine is not in the list, it should be saved first then comes the stock.
    @Test
    void addItemSavesMedicineThenStockWhenMedicineIsNew()
            throws SQLException {
        Connection connection = mock(Connection.class);
        mockMedicineLookup(connection, null);
        PreparedStatement saveMedicine = mockStatement(connection,
                QueryConstants.ADD_MEDICINE_STATEMENT);
        PreparedStatement saveStock = mockStatement(connection,
                QueryConstants.ADD_MEDICINE_STOCK_STATEMENT);

        MedicineStock saved;
        try (MockedStatic<ConnectionHelper> helper = mockConnectionHelper(connection)) {
            saved = dao.addItem(newItem());
            helper.verify(ConnectionHelper::getConnection);
        }

        assertNotNull(saved);
        assertNotNull(saved.getId());
        assertNotNull(saved.getMedicine().getId());
        verify(connection).setAutoCommit(false);
        verify(saveMedicine).setString(2, "Paracetamol");
        verify(saveMedicine).setString(3, "Analgesic");
        verify(saveMedicine).executeUpdate();
        verify(saveStock).setString(2, saved.getMedicine().getId());
        verify(saveStock).setString(3, "personnel-1");
        verify(saveStock).setInt(5, 100);
        verify(saveStock).executeUpdate();
        verify(connection).commit();
        verify(connection, never()).rollback();
    }

    //If the medicine is already in the list, the stock is saved.
    @Test
    void addItemSavesOnlyStockWhenMedicineIsListed() throws SQLException {
        Connection connection = mock(Connection.class);
        mockMedicineLookup(connection, "medicine-7");
        PreparedStatement saveStock = mockStatement(connection,
                QueryConstants.ADD_MEDICINE_STOCK_STATEMENT);

        MedicineStock saved;
        try (MockedStatic<ConnectionHelper> helper =
                     mockConnectionHelper(connection)) {
            saved = dao.addItem(newItem());
            helper.verify(ConnectionHelper::getConnection);
        }

        assertEquals("medicine-7", saved.getMedicine().getId());
        verify(connection, never()).prepareStatement(
                QueryConstants.ADD_MEDICINE_STATEMENT);
        verify(saveStock).setString(2, "medicine-7");
        verify(connection).commit();
    }

    //If an ID is already set then it is kept instead of creating a new one.
    @Test
    void addItemKeepsTheIdThatIsAlreadySet() throws SQLException {
        Connection connection = mock(Connection.class);
        mockMedicineLookup(connection, "medicine-7");
        PreparedStatement saveStock = mockStatement(connection,
                QueryConstants.ADD_MEDICINE_STOCK_STATEMENT);
        MedicineStock item = newItem();
        item.setId("stock-1");

        MedicineStock saved;
        try (MockedStatic<ConnectionHelper> helper =
                     mockConnectionHelper(connection)) {
            saved = dao.addItem(item);
            helper.verify(ConnectionHelper::getConnection);
        }

        assertEquals("stock-1", saved.getId());
        verify(saveStock).setString(1, "stock-1");
    }

    //Saving the given stock fails so it will roll back.
    @Test
    void addItemRollsBackAndReturnsNullWhenSavingFails()
            throws SQLException {
        Connection connection = mock(Connection.class);
        mockMedicineLookup(connection, "medicine-7");
        PreparedStatement saveStock = mockStatement(connection,
                QueryConstants.ADD_MEDICINE_STOCK_STATEMENT);
        when(saveStock.executeUpdate()).thenThrow(new SQLException("insert failed"));

        try (MockedStatic<ConnectionHelper> helper =
                     mockConnectionHelper(connection)) {
            assertNull(dao.addItem(newItem()));
            helper.verify(ConnectionHelper::getConnection);
        }

        verify(connection).rollback();
        verify(connection, never()).commit();
    }

    //If no database connection, nothing is saved.
    @Test
    void addItemReturnsNullWhenThereIsNoConnection() {
        try(MockedStatic<ConnectionHelper> helper =
                    mockStatic(ConnectionHelper.class)) {
            helper.when(ConnectionHelper::getConnection)
                    .thenThrow(new SQLException("there is no connection"));

            assertNull(dao.addItem(newItem()));
        }
    }
}
