package com.vorragun.productmanagement

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.vorragun.productmanagement.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var dbHelper: ProductDbHelper
    private lateinit var productAdapter: ProductAdapter

    private val addEditProductLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == RESULT_OK) {
            loadProducts()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "จัดการสินค้า"

        dbHelper = ProductDbHelper(this)

        setupRecyclerView()

        binding.fabAddProduct.setOnClickListener {
            openAddProductActivity()
        }

        loadProducts()
    }

    private fun setupRecyclerView() {
        productAdapter = ProductAdapter(
            emptyList(),
            onItemClick = { product -> showProductDetail(product) },
            onEditClick = { product -> editProduct(product) },
            onDeleteClick = { product -> deleteProduct(product) }
        )
        binding.recyclerViewProducts.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewProducts.adapter = productAdapter
    }

    private fun openAddProductActivity() {
        val intent = Intent(this, AddEditProductActivity::class.java)
        addEditProductLauncher.launch(intent)
    }

    private fun loadProducts() {
        val products = dbHelper.getAllProducts()
        productAdapter.updateProducts(products)
    }

    private fun showProductDetail(product: Product) {
        val intent = Intent(this, ProductDetailActivity::class.java)
        intent.putExtra("product_id", product.id)
        startActivity(intent)
    }

    private fun editProduct(product: Product) {
        val intent = Intent(this, AddEditProductActivity::class.java)
        intent.putExtra("product_id", product.id)
        addEditProductLauncher.launch(intent)
    }

    private fun deleteProduct(product: Product) {
        android.app.AlertDialog.Builder(this)
            .setTitle("ลบสินค้า")
            .setMessage("คุณแน่ใจว่าต้องการลบ ${product.name}?")
            .setPositiveButton("ลบ") { _, _ ->
                dbHelper.deleteProduct(product.id)
                loadProducts()
            }
            .setNegativeButton("ยกเลิก", null)
            .show()
    }
}
