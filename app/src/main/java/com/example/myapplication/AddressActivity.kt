package com.example.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

data class Address(
    val receiverName: String,
    val phone: String,
    val address: String,
    val city: String,
    val zipCode: String
)

class AddressActivity : AppCompatActivity() {

    private val addressList = mutableListOf<Address>()
    private lateinit var layoutAddressList: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_address)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        val etReceiverName = findViewById<EditText>(R.id.etReceiverName)
        val etPhone = findViewById<EditText>(R.id.etPhone)
        val etAddress = findViewById<EditText>(R.id.etAddress)
        val etCity = findViewById<EditText>(R.id.etCity)
        val etZipCode = findViewById<EditText>(R.id.etZipCode)
        val btnSaveAddress = findViewById<Button>(R.id.btnSaveAddress)
        layoutAddressList = findViewById(R.id.layoutAddressList)

        ivBack.setOnClickListener {
            finish()
        }

        btnSaveAddress.setOnClickListener {
            val receiverName = etReceiverName.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val address = etAddress.text.toString().trim()
            val city = etCity.text.toString().trim()
            val zipCode = etZipCode.text.toString().trim()

            if (receiverName.isEmpty() || phone.isEmpty() || address.isEmpty() || city.isEmpty() || zipCode.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val newAddress = Address(receiverName, phone, address, city, zipCode)
            addressList.add(newAddress)
            displayAddresses()

            etReceiverName.text.clear()
            etPhone.text.clear()
            etAddress.text.clear()
            etCity.text.clear()
            etZipCode.text.clear()

            Toast.makeText(this, "Address saved!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun displayAddresses() {
        layoutAddressList.removeAllViews()

        for ((index, address) in addressList.withIndex()) {
            val addressView = layoutInflater.inflate(R.layout.item_address, null)

            val tvReceiverName = addressView.findViewById<TextView>(R.id.tvReceiverName)
            val tvPhone = addressView.findViewById<TextView>(R.id.tvPhone)
            val tvAddress = addressView.findViewById<TextView>(R.id.tvAddress)
            val tvCityZip = addressView.findViewById<TextView>(R.id.tvCityZip)

            tvReceiverName.text = address.receiverName
            tvPhone.text = address.phone
            tvAddress.text = address.address
            tvCityZip.text = "${address.city}, ${address.zipCode}"

            layoutAddressList.addView(addressView)
        }
    }
}
