package com.rocs.rc.ohs.data.dao.additem.impl;

import com.rocs.rc.ohs.app.model.medicine.Medicine;
import com.rocs.rc.ohs.app.model.medicine.MedicineStock;
import com.rocs.rc.ohs.data.connection.ConnectionHelper;
import com.rocs.rc.ohs.data.dao.additem.AddItemDao;
import com.rocs.rc.ohs.data.utils.QueryConstants;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

/**
 * Implementation of {@link AddItemDao}.
 */
public class AddItemDaoImpl implements AddItemDao {

    /**
     * Adds an item to medicine inventory.
     * If the medicine is not in list, it is saved first.
     * Both saves in one transaction, so if one fails, nothing
     * is kept. Any ID missing is made new here. Like for stock,
     * and one for medicine that is new.
     *
     * @param item The medicine to add. Medicine, personnel,
     *             and expiration date must be set.
     * @return The saved {@link MedicineStock}, null if saving failed.
     * @throws IllegalArgumentException If required values is missing.
     */
    @Override
    public MedicineStock addItem(MedicineStock item)
            throws IllegalArgumentException {
        if (item == null
                || item.getMedicine() == null
                || item.getPersonnel() == null
                || item.getExpirationDate() == null) {
            throw new IllegalArgumentException(
                    "Medicine, personnel and expiration date are required.");
        }
        try (Connection connection = ConnectionHelper.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Medicine medicine = item.getMedicine();
                String medicineId = findMedicineId(connection, medicine);
                if (medicineId == null) {
                    medicineId = newIdIfMissing(medicine.getId());
                    saveMedicine(connection, medicine, medicineId);
                }
                String stockid = newIdIfMissing(item.getId());
                savesStock(connection, item, stockid, medicineId);
                connection.commit();

                //The IDs are set only once everything si saved.
                medicine.setId(medicineId);
                item.setId(stockid);
                return item;
            } catch (SQLException ex) {
                connection.rollback();
                System.out.println("Could not add item: " + ex.getMessage());
            }
        } catch (SQLException ex) {
            System.out.println("Could not add item to list: " + ex.getMessage());
        }
        return null;
    }

    /**
     * Checks if medicine is in the list, matching by its name.
     * Capital letters and extra space doesn't matter.
     *
     * @param connection The connection for current transaction.
     * @param medicine The medicine to look in.
     * @return The ID of listed medicine, null if not listed.
     * @throws SQLException If the query fails.
     */
    private String findMedicineId(Connection connection, Medicine medicine)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                QueryConstants.FIND_MEDICINE_BY_NAME_STATEMENT)) {
            statement.setString(1, medicine.getMedicineName());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getString(1);
                }
            }
        }
        return null;
    }

    /**
     * Saves a medicine that is not in the medicine list yet .
     *
     * @param connection The current transaction.
     * @param medicine The medicine to save.
     * @param medicineId The ID to save it with.
     * @throws SQLException If the medicine cannot be saved.
     */
    private void saveMedicine(Connection connection, Medicine medicine,
                              String medicineId)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                QueryConstants.ADD_MEDICINE_STATEMENT)) {
            String category = null;
            if (medicine.getCategory() != null) {
                category = medicine.getCategory().getCategoryName();
            }
            statement.setString(1, medicineId);
            statement.setString(2, medicine.getMedicineName());
            statement.setString(3, category);
            statement.setString(4, medicine.getUnit());
            statement.executeUpdate();
        }
    }

    /**
     * Saves the stock of the given medicine.
     *
     * @param connection The current transaction.
     * @param item       The medicine stock to save.
     * @param stockId    The ID to save the stock medicine with.
     * @param medicineId The ID of the medicine it belongs to.
     * @throws SQLException If the stock cannot be saved.
     */
    private void savesStock(Connection connection, MedicineStock item,
                            String stockId, String medicineId)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                QueryConstants.ADD_MEDICINE_STOCK_STATEMENT)) {
            Date expirationDate =
                    Date.valueOf(item.getExpirationDate().toLocalDate());
            statement.setString(1, stockId);
            statement.setString(2, medicineId);
            statement.setString(3, item.getPersonnel().getId());
            statement.setString(4, item.getBatchNumber());
            statement.setInt(5, item.getQuantityReceived());
            statement.setDate(6, expirationDate);
            statement.executeUpdate();
        }
    }

    /**
     * Keeps the ID if there is none, or makes a new one if there isn't given.
     *
     * @param id The current ID, can be null or blank.
     * @return The same ID, or new UUID if empty.
     */
    private String newIdIfMissing(String id) {
        if (id == null || id.trim().isEmpty()) {
            return UUID.randomUUID().toString();
        }
        return id;
    }

}
