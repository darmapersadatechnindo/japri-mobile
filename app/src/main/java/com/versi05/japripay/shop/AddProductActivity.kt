package com.versi05.japripay.shop

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.View.VISIBLE
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.cloudinary.Cloudinary
import com.cloudinary.utils.ObjectUtils
import com.versi05.japripay.R
import com.versi05.japripay.base.BaseActivity
import com.versi05.japripay.base.BaseAdapter
import com.versi05.japripay.components.ImagesUtils.loadImage
import com.versi05.japripay.components.showToast
import com.versi05.japripay.databinding.ActivityAddProductBinding
import com.versi05.japripay.databinding.ListVatiantBinding
import com.versi05.japripay.libs.TextUtils.setRequiredLabel
import com.versi05.japripay.rest.PrimaryServer.addProduct
import com.versi05.japripay.rest.PrimaryServer.listWallet
import com.versi05.japripay.rest.PrimaryServer.productCategory
import com.versi05.japripay.shop.fragment.AddVariantFragment
import com.versi05.japripay.shop.utils.ClassShop.getImageData
import com.versi05.japripay.shop.utils.ClassShop.setImageUri
import com.versi05.japripay.shop.utils.ClassShop.setOnDataUpdated
import com.versi05.japripay.shop.utils.ClassShop.showImages
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

class AddProductActivity : BaseActivity() {
    private lateinit var binding: ActivityAddProductBinding
    var isSpinneOperator = false
    private var category = ""
    private var clickedPos = -1
    private var selectedImageUri: Uri? = null
    private var listVariant = JSONArray()
    private var listIMage = JSONArray()
    private val cloudinary =
        Cloudinary("cloudinary://468991264786998:FZPhtKcSBygSRBS-ilujNv2qJkM@dtmnzxwiv")
    private var isUploadingImage = false
    private var uploadDialog: AlertDialog? = null

    private lateinit var variantAdapter : BaseAdapter<ListVatiantBinding>
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddProductBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(true)
        setView(binding.root)
        binding.top.setOnClickListener {
            val resultIntent = Intent()
            resultIntent.putExtra("product_updated", true)
            setResult(RESULT_OK, resultIntent)
            finish()
        }
        binding.labelName.setRequiredLabel("Nama Produk")
        binding.labelBrand.setRequiredLabel("Merk Produk")
        binding.labelKategori.setRequiredLabel("Kategori Produk")
        binding.labelDesc.setRequiredLabel("Deskripsi Produk")
        binding.labelDiscount.setRequiredLabel("Diskon Produk")
        binding.labelBack.setRequiredLabel("Cash Back")
        loadImages()
        lifecycleScope.launch {
            val emoney = productCategory()
            val categoryList = mutableListOf<String>()
            val categoryIdList = mutableListOf<String>()
            for (i in 0 until emoney.length()) {
                val item = emoney.getJSONObject(i)
                val category = item.getString("name")
                if (category.isNotEmpty() && !categoryList.contains(category)) {
                    categoryList.add(category)
                }
                val categoryId = item.getString("id")
                if (categoryId.isNotEmpty() && !categoryIdList.contains(categoryId)) {
                    categoryIdList.add(categoryId)
                }
            }
            val adapterEmoney  = object : ArrayAdapter<String>(
                this@AddProductActivity,
                android.R.layout.simple_spinner_item,
                categoryList
            ) {
                override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                    val view = super.getDropDownView(position, convertView, parent)
                    view.setBackgroundColor(Color.WHITE)
                    (view as TextView).setTextColor(Color.BLACK)
                    return view
                }
            }
            adapterEmoney.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerKategori.adapter = adapterEmoney
            binding.spinnerKategori.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                    if (!isSpinneOperator) {
                        isSpinneOperator = true
                        return
                    }
                    category = categoryIdList[position]
                }

                override fun onNothingSelected(parent: AdapterView<*>) {}
            }
        }

        binding.addVideo.setOnClickListener {
            pickVideoLauncher.launch("video/*")
        }
        variantAdapter = BaseAdapter(
            items = listOf(),
            inflate = ListVatiantBinding::inflate,
            bind = { binding, item ->
                binding.name.text = item.getString("variant_name")
                binding.price.text = item.getString("price")
                binding.stock.text = item.getString("stock")
                binding.weight.text = item.getString("weight")
            }
        )
        binding.listVariant.adapter = variantAdapter
        binding.listVariant.layoutManager = LinearLayoutManager(this)
        variantAdapter.onItemClick = { json, holder->
            listVariant.remove(holder.position)
            loadVariant()
        }
        binding.addVariant.setOnClickListener {
            val dialog = AddVariantFragment()
            dialog.onItemClick = { name, price, stock,weight ->
                listVariant.put(
                    JSONObject().apply {
                        put("variant_name",name)
                        put("price",price)
                        put("stock",stock)
                        put("weight",weight)
                    }
                )
                loadVariant()
            }
            dialog.show(supportFragmentManager, "CheckOutDialog")
        }
        binding.submit.setOnClickListener {
            val listImages = getSelectedUri()
            if(listImages.length() == 0){
                showToast("Foto tidak boleh kosong",false)
                return@setOnClickListener
            }
            if(binding.name.text.toString().isEmpty()){
                showToast("Nama tidak boleh kosong",false)
                return@setOnClickListener
            }
            if(binding.brand.text.toString().isEmpty()){
                showToast("Merk tidak boleh kosong",false)
                return@setOnClickListener
            }
            if(binding.desc.text.toString().isEmpty()){
                showToast("Deskripsi tidak boleh kosong",false)
                return@setOnClickListener
            }
            if(binding.discount.text.toString().isEmpty()){
                showToast("Diskon tidak boleh kosong",false)
                return@setOnClickListener
            }
            if(binding.cashBack.text.toString().isEmpty()){
                showToast("Cashback tidak boleh kosong",false)
                return@setOnClickListener
            }
            if(listVariant.length() == 0){
                showToast("Varian tidak boleh kosong",false)
                return@setOnClickListener
            }
            lifecycleScope.launch {
                val response = addProduct(
                    binding.name.text.toString(),
                    binding.brand.text.toString(),
                    category,
                    binding.desc.text.toString(),
                    binding.discount.text.toString(),
                    binding.cashBack.text.toString(),
                    listImages.toString(),
                    listVariant.toString()
                )
                if(response.getInt("code") == 200){
                    showToast("Berhasil menambahkan produk",true)
                    listIMage = JSONArray()
                    loadImages()
                    listVariant = JSONArray()
                    loadVariant()
                    binding.name.setText("")
                    binding.brand.setText("")
                    binding.desc.setText("")
                    binding.discount.setText("")
                    binding.cashBack.setText("")
                    val resultIntent = Intent()
                    resultIntent.putExtra("product_updated", true)
                    setResult(RESULT_OK, resultIntent)
                    finish()
                }
            }

        }

    }
    fun showUploadDialog() {
        if (uploadDialog == null) {
            uploadDialog = AlertDialog.Builder(this)
                .setTitle("Uploading Image")
                .setMessage("Mohon tunggu ya sampai upload selesai, baru bisa pilih gambar lain")
                .setCancelable(false)
                .create()
        }
        uploadDialog?.show()
    }

    fun dismissUploadDialog() {
        uploadDialog?.dismiss()
        uploadDialog = null
    }

    suspend fun uploadImageToCloudinary(imagePath: String): String? {
        return withContext(Dispatchers.IO) {
            try {
                val file = File(imagePath)
                val result = cloudinary.uploader().upload(file, ObjectUtils.emptyMap())
                Log.d("responseUpload",result.toString())
                result["secure_url"] as? String
            } catch (e: Exception) {
                e.printStackTrace()
                Log.d("responseUpload",e.toString())
                null
            }
        }
    }
    fun loadImages(){
        showImages(binding.listFoto,
            onPickImage = { pos ->
                clickedPos = pos
                pickImageLauncher.launch("image/*")
            }
        )
        listIMage = getImageData()
        setOnDataUpdated {
            listIMage = getImageData()
        }
    }
    fun loadVariant(){
        if(listVariant.length() > 0){
            binding.titleVariant.visibility = VISIBLE
        }else{
            binding.titleVariant.visibility = View.GONE
        }
        variantAdapter.updateDataFromJsonArray(listVariant)
    }
    private val pickVideoLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            showVideo(uri)
        }
    }
    private fun showVideo(uri: Uri) {
        binding.addVideo.visibility = View.GONE
        binding.videoView.apply {
            setVideoURI(uri)
            visibility = View.VISIBLE
            setOnPreparedListener { mediaPlayer ->
                mediaPlayer.isLooping = true
                seekTo(1)
            }
            setOnClickListener {
                if (isPlaying) pause() else start()
            }
        }
        binding.changeVideo.visibility = View.VISIBLE
        binding.changeVideo.setOnClickListener {
            pickVideoLauncher.launch("video/*")
        }
    }

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            setImageUri(clickedPos, it.toString())
            isUploadingImage = true
            showUploadDialog()
            CoroutineScope(Dispatchers.Main).launch {
                selectedImageUri?.let { uri ->
                    val imagePath = getRealPathFromURI(it)
                    val uploadedUrl = uploadImageToCloudinary(imagePath)
                    if(uploadedUrl != null){
                        setImageUri(clickedPos, uploadedUrl.toString())
                    }
                    dismissUploadDialog()
                    isUploadingImage = false
                }
            }
        }
    }
    private fun getRealPathFromURI(uri: Uri): String {
        val inputStream = contentResolver.openInputStream(uri)
        val file = File(cacheDir, "temp_image_${System.currentTimeMillis()}.jpg")
        inputStream?.use { input ->
            FileOutputStream(file).use { output ->
                input.copyTo(output)
            }
        }
        return file.absolutePath
    }


    fun getSelectedUri(): JSONArray {
        val selectedArray = JSONArray()
        for (i in 0 until listIMage.length()) {
            val obj = listIMage.getJSONObject(i)
            val uriStr = obj.optString("uri")
            if (!uriStr.isNullOrEmpty() && uriStr != "null") {
                selectedArray.put(JSONObject().apply {
                    put("uri", uriStr)
                })
            }
        }
        return selectedArray
    }


}