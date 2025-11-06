package com.pakbeni4.kasirtuanmuda.utils

/**
 * SecureDataHelper - Helper class untuk enkripsi data sensitif
 * Khususnya untuk data transaksi dan data sensitif lainnya
 */
class SecureDataHelper {

    private val cryptoManager = CryptoManager()

    /**
     * Enkripsi data transaksi sensitif
     * Enkripsi: total amount, payment method, customer info (jika ada)
     */
    fun encryptTransactionData(data: Map<String, Any>): Map<String, Any> {
        val encryptedData = data.toMutableMap()

        // Enkripsi total amount (jika ada)
        data["totalAmount"]?.let {
            val amount = it.toString()
            encryptedData["totalAmount"] = cryptoManager.encrypt(amount)
        }

        // Enkripsi payment method (jika ada)
        data["paymentMethod"]?.let {
            encryptedData["paymentMethod"] = cryptoManager.encrypt(it.toString())
        }

        // Enkripsi customer name (jika ada)
        data["customerName"]?.let {
            encryptedData["customerName"] = cryptoManager.encrypt(it.toString())
        }

        // Enkripsi customer phone (jika ada)
        data["customerPhone"]?.let {
            encryptedData["customerPhone"] = cryptoManager.encrypt(it.toString())
        }

        return encryptedData
    }

    /**
     * Dekripsi data transaksi
     */
    fun decryptTransactionData(data: Map<String, Any>): Map<String, Any> {
        val decryptedData = data.toMutableMap()

        // Dekripsi total amount
        data["totalAmount"]?.let {
            try {
                decryptedData["totalAmount"] = cryptoManager.decrypt(it.toString())
            } catch (e: Exception) {
                // Jika dekripsi gagal, mungkin data belum dienkripsi
                decryptedData["totalAmount"] = it
            }
        }

        // Dekripsi payment method
        data["paymentMethod"]?.let {
            try {
                decryptedData["paymentMethod"] = cryptoManager.decrypt(it.toString())
            } catch (e: Exception) {
                decryptedData["paymentMethod"] = it
            }
        }

        // Dekripsi customer name
        data["customerName"]?.let {
            try {
                decryptedData["customerName"] = cryptoManager.decrypt(it.toString())
            } catch (e: Exception) {
                decryptedData["customerName"] = it
            }
        }

        // Dekripsi customer phone
        data["customerPhone"]?.let {
            try {
                decryptedData["customerPhone"] = cryptoManager.decrypt(it.toString())
            } catch (e: Exception) {
                decryptedData["customerPhone"] = it
            }
        }

        return decryptedData
    }

    /**
     * Enkripsi nomor telepon
     */
    fun encryptPhoneNumber(phone: String): String {
        return if (phone.isNotEmpty()) {
            cryptoManager.encrypt(phone)
        } else {
            phone
        }
    }

    /**
     * Dekripsi nomor telepon
     */
    fun decryptPhoneNumber(encryptedPhone: String): String {
        return if (encryptedPhone.isNotEmpty()) {
            try {
                cryptoManager.decrypt(encryptedPhone)
            } catch (e: Exception) {
                encryptedPhone // Return original jika dekripsi gagal
            }
        } else {
            encryptedPhone
        }
    }

    /**
     * Enkripsi email
     */
    fun encryptEmail(email: String): String {
        return if (email.isNotEmpty()) {
            cryptoManager.encrypt(email)
        } else {
            email
        }
    }

    /**
     * Dekripsi email
     */
    fun decryptEmail(encryptedEmail: String): String {
        return if (encryptedEmail.isNotEmpty()) {
            try {
                cryptoManager.decrypt(encryptedEmail)
            } catch (e: Exception) {
                encryptedEmail
            }
        } else {
            encryptedEmail
        }
    }

    /**
     * Enkripsi data JSON
     * Berguna untuk menyimpan data kompleks yang terenkripsi
     */
    fun encryptJsonData(jsonData: String): String {
        return cryptoManager.encrypt(jsonData)
    }

    /**
     * Dekripsi data JSON
     */
    fun decryptJsonData(encryptedJson: String): String {
        return try {
            cryptoManager.decrypt(encryptedJson)
        } catch (e: Exception) {
            "{}" // Return empty JSON jika dekripsi gagal
        }
    }

    /**
     * Hash sensitive data untuk pencarian
     * Berguna untuk membandingkan data tanpa mendekripsi
     */
    fun hashForSearch(data: String): String {
        return cryptoManager.hashPassword(data)
    }

    companion object {
        // Singleton instance
        @Volatile
        private var INSTANCE: SecureDataHelper? = null

        fun getInstance(): SecureDataHelper {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SecureDataHelper().also { INSTANCE = it }
            }
        }
    }
}

