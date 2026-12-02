package com.rocs.rc.ohs.data.dao.medicine.impl;

import com.rocs.rc.ohs.app.model.medicine.Medicine;
import com.rocs.rc.ohs.app.model.medicine.MedicineCategory;
import com.rocs.rc.ohs.app.model.medicine.MedicineStock;
import com.rocs.rc.ohs.data.connection.ConnectionHelper;
import com.rocs.rc.ohs.data.dao.medicine.MedicineStockDao;
import com.rocs.rc.ohs.data.utils.QueryConstants;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * it is the implementation of medicine stock data access.
 */
public class MedicineStockDaoImpl implements MedicineStockDao {

    /**
     * Retrieves all medicine stock records.
     *
     * @return a list of medicine stock records
     */
    @Override
    public List<MedicineStock> getAllMedicineStock() {
        List<MedicineStock> stockList = new ArrayList<>();

        try (Connection con = ConnectionHelper.getConnection();
             PreparedStatement statement = con.prepareStatement(
                     QueryConstants.SELECT_ALL_MEDICINE_STOCK);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                stockList.add(mapToMedicineStock(resultSet));
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to retrieve medicine stock records", e);
        }

        return stockList;
    }

    /**
     * Searches medicine stock records using a keyword.
     *
     * @param keyword the medicine name or category keyword
     * @return a list of matching medicine stock records
     */
    @Override
    public List<MedicineStock> searchMedicineStock(String keyword) {
        List<MedicineStock> searchResults = new ArrayList<>();

        if (keyword == null || keyword.trim().isEmpty()) {
            return searchResults;
        }

        String pattern = "%" + keyword.trim() + "%";

        try (Connection con = ConnectionHelper.getConnection();
             PreparedStatement statement = con.prepareStatement(
                     QueryConstants.SEARCH_MEDICINE_STOCK)) {

            statement.setString(1, pattern);
            statement.setString(2, pattern);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    searchResults.add(mapToMedicineStock(resultSet));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to search medicine stock records", e);
        }

        return searchResults;
    }

    /**
     * Maps a result set row to a MedicineStock object.
     *
     * @param resultSet the result set containing stock information
     * @return the mapped medicine stock object
     * @throws SQLException if a database access error occurs
     */
    private MedicineStock mapToMedicineStock(ResultSet resultSet)
            throws SQLException {

        MedicineStock medicineStock = new MedicineStock();

        medicineStock.setId(resultSet.getString("medicine_stock_id"));
        medicineStock.setBatchNumber(
                resultSet.getString("batch_number"));
        medicineStock.setQuantityReceived(
                resultSet.getInt("quantity_received"));
        medicineStock.setStatus(resultSet.getString("status"));

        if (resultSet.getDate("expiration_date") != null) {
            medicineStock.setExpirationDate(
                    resultSet.getDate("expiration_date")
                            .toLocalDate().atStartOfDay());
        }

        Medicine medicine = new Medicine();
        medicine.setId(resultSet.getString("medicine_id"));
        medicine.setMedicineName(
                resultSet.getString("medicine_name"));
        medicine.setUnit(resultSet.getString("unit"));

        MedicineCategory category = new MedicineCategory();
        category.setId(resultSet.getString("category_id"));
        category.setCategoryName(
                resultSet.getString("category_name"));

        medicine.setCategory(category);
        medicineStock.setMedicine(medicine);

        return medicineStock;
    }

    @Override
    public int getRemainingStock(String medicineStockId) {

        if (medicineStockId == null || medicineStockId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Medicine stock ID cannot be empty");
        }

        try (Connection con = ConnectionHelper.getConnection();
             PreparedStatement statement = con.prepareStatement(
                     QueryConstants.SELECT_REMAINING_STOCK)) {

            statement.setString(1, medicineStockId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("remaining_quantity");
                }
            }

        } catch (SQLException ex) {
            throw new RuntimeException(
                    "Error retrieving remaining stock", ex);
        }

        return 0;
    }
}

