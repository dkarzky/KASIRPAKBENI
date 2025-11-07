package com.pakbeni4.kasirtuanmuda

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.pakbeni4.kasirtuanmuda.database.FirestoreCollections
import com.pakbeni4.kasirtuanmuda.database.TransactionModel

class TransactionActivity : AppCompatActivity() {

    private lateinit var firestore: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    private lateinit var recyclerViewTransactions: RecyclerView
    private lateinit var transactionAdapter: TransactionAdapter
    private val allTransactions = mutableListOf<TransactionModel>()

    private lateinit var spinnerStatus: Spinner
    private lateinit var autoCompleteCustomer: AutoCompleteTextView
    private lateinit var checkBoxCash: CheckBox
    private lateinit var checkBoxCard: CheckBox
    private lateinit var radioGroupPayment: RadioGroup

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_transaction)

        firestore = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        initViews()
        setupRecyclerView()
        setupFilters()
        loadTransactions()
    }

    private fun initViews() {
        recyclerViewTransactions = findViewById(R.id.recyclerViewTransactions)
        spinnerStatus = findViewById(R.id.spinnerStatus)
        autoCompleteCustomer = findViewById(R.id.autoCompleteCustomer)
        checkBoxCash = findViewById(R.id.checkBoxCash)
        checkBoxCard = findViewById(R.id.checkBoxCard)
        radioGroupPayment = findViewById(R.id.radioGroupPayment)

        // Setup FAB
        findViewById<View>(R.id.fabAddTransaction)?.setOnClickListener {
            Toast.makeText(this, "Gunakan menu Kasir untuk membuat transaksi", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupRecyclerView() {
        transactionAdapter = TransactionAdapter(allTransactions)
        recyclerViewTransactions.apply {
            layoutManager = LinearLayoutManager(this@TransactionActivity)
            adapter = transactionAdapter
        }
    }

    private fun setupFilters() {
        // Setup status spinner
        val statusOptions = arrayOf("Semua", "Hari Ini", "Minggu Ini", "Bulan Ini")
        val statusAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, statusOptions)
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerStatus.adapter = statusAdapter

        spinnerStatus.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                filterTransactions()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Setup search by cashier - using TextWatcher for AutoCompleteTextView
        autoCompleteCustomer.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterTransactions()
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }

    private fun loadTransactions() {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            Toast.makeText(this, "User tidak terautentikasi", Toast.LENGTH_SHORT).show()
            return
        }

        // Get user role first
        firestore.collection(FirestoreCollections.USERS)
            .document(currentUser.uid)
            .get()
            .addOnSuccessListener { userDoc ->
                val userRole = userDoc.getString("role") ?: ""

                var query: Query = firestore.collection(FirestoreCollections.TRANSACTIONS)
                    .orderBy("createdAt", Query.Direction.DESCENDING)

                // If user is kasir, only show their transactions
                if (userRole == "kasir") {
                    query = query.whereEqualTo("cashierId", currentUser.uid)
                }

                // Load transactions
                query.addSnapshotListener { snapshots, error ->
                    if (error != null) {
                        Log.e("TransactionActivity", "Error loading transactions", error)
                        Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                        return@addSnapshotListener
                    }

                    allTransactions.clear()
                    snapshots?.forEach { doc ->
                        try {
                            val transaction = doc.toObject(TransactionModel::class.java).copy(id = doc.id)
                            allTransactions.add(transaction)
                        } catch (e: Exception) {
                            Log.e("TransactionActivity", "Error parsing transaction", e)
                        }
                    }

                    filterTransactions()
                }
            }
            .addOnFailureListener { e ->
                Log.e("TransactionActivity", "Error loading user role", e)
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun filterTransactions() {
        val selectedStatus = spinnerStatus.selectedItem?.toString() ?: "Semua"
        val searchText = autoCompleteCustomer.text.toString().lowercase()

        val now = System.currentTimeMillis()
        val oneDayMs = 24 * 60 * 60 * 1000L
        val oneWeekMs = 7 * oneDayMs
        val oneMonthMs = 30 * oneDayMs

        val filtered = allTransactions.filter { transaction ->
            // Filter by time period
            val timeMatch = when (selectedStatus) {
                "Hari Ini" -> (now - transaction.createdAt) < oneDayMs
                "Minggu Ini" -> (now - transaction.createdAt) < oneWeekMs
                "Bulan Ini" -> (now - transaction.createdAt) < oneMonthMs
                else -> true // "Semua"
            }

            // Filter by cashier name search
            val searchMatch = if (searchText.isNotEmpty()) {
                transaction.cashierName.lowercase().contains(searchText)
            } else {
                true
            }

            timeMatch && searchMatch
        }

        transactionAdapter.updateData(filtered)

        // Show empty message if no results
        if (filtered.isEmpty()) {
            Toast.makeText(this, "Tidak ada transaksi ditemukan", Toast.LENGTH_SHORT).show()
        }
    }
}

