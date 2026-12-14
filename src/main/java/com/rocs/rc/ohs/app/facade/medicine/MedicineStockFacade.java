    package com.rocs.rc.ohs.app.facade.medicine;

    import com.rocs.rc.ohs.app.model.medicine.MedicineStock;

<<<<<<< HEAD
    import java.time.LocalDateTime;
=======
>>>>>>> fe875f96be092a6172e9939d1d2808a7d08c1c1f
    import java.util.List;

    public interface MedicineStockFacade {
        /**
         * Retrieves the whole medicine inventory.
         *
         * @return A {@link List} of all {@link MedicineStock} records.
         */
        List<MedicineStock> getAllStock();

        /**
         * Searches the medicine inventory. Returns the whole inventory
         * if the keyword is blank.
         *
         * @param keyword The keyword to search for in medicine
         * names or categories.
         * @return A {@link List} of matching {@link MedicineStock} records.
         */
        List<MedicineStock> searchStock(String keyword);
<<<<<<< HEAD

        /**
         * Determines the stock level based on the remaining quantity.
         *
         * @param quantity the remaining medicine quantity
         * @return the stock level (OUT OF STOCK, LOW STOCK, or ENOUGH)
         */
        String getStockLevel(int quantity);

        /**
         * Determines the expiry status of a medicine stock.
         *
         * @param expirationDate the expiration date of the medicine
         * @return  EXPIRED, EXPIRING SOON, or NOT EXPIRED
         */
        String getExpiryStatus (LocalDateTime expirationDate);
    }

=======
    }
>>>>>>> fe875f96be092a6172e9939d1d2808a7d08c1c1f
