package com.didik.belipulsa.ui.history

import android.Manifest
import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.JSONObjectRequestListener
import com.bumptech.glide.Glide
import com.didik.belipulsa.databinding.ActivityDetailHistoryBinding
import com.didik.belipulsa.helper.Cons
import com.didik.belipulsa.helper.MyUtil
import com.didik.belipulsa.helper.See
import com.github.dhaval2404.imagepicker.ImagePicker
import com.karumi.dexter.Dexter
import com.karumi.dexter.MultiplePermissionsReport
import com.karumi.dexter.PermissionToken
import com.karumi.dexter.listener.PermissionRequest
import com.karumi.dexter.listener.multi.MultiplePermissionsListener
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

class DetailHistoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailHistoryBinding
    var file: File? = null
    var fileName = ""
    var id = 0

    private val REQUEST_CODE_PERMISSIONS = 10
    private val REQUEST_IMAGE_CAPTURE = 1
    private val REQUEST_IMAGE_PICK = 2

    private val REQUIRED_PERMISSIONS = mutableListOf(
        Manifest.permission.CAMERA
    ).apply {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(Manifest.permission.READ_MEDIA_IMAGES)
        }
    }.toTypedArray()

    lateinit var progressDialog: Dialog
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailHistoryBinding.inflate(layoutInflater)
        supportActionBar?.hide()
        setContentView(binding.root)
        progressDialog = MyUtil.progressDialog(binding.root.context)

        val intentExtras = intent.extras
         id = intentExtras?.getInt(Cons.id)!!
        intentExtras?.let {
            MyUtil.setToolbar(
                this,
                "Detail Transaksi " + it.getString(Cons.nohp),
                binding.include.btnBack,
                binding.include.tvTitle
            )
            binding.imgFotoOperator.setImageUrl(Cons.BASE_URL_IMAGE + it.getString(Cons.icon_menu))
            binding.tvTipeTrx.text = it.getString(Cons.bank)
            binding.tvNoRek.text = it.getString(Cons.norekening)
            binding.tvJumlahTrx.text = it.getString(Cons.nominal)
                ?.let { MyUtil.numberToCurrency(it.toInt()) }
            it.getString(Cons.upload)?.let { upload ->
                binding.TvpilihFile.text = "Pilih File bukti transfer lagi."
                Glide.with(this)
                    .load(Cons.BASE_URL_IMAGE + upload)
                    .into(binding.IvBuktiTranfer)
            }
            binding.TvpilihFile.setOnClickListener {
//                handleFileSelection(intentExtras)

                if (allPermissionsGranted()) {

                    // Izin telah diberikan, lanjutkan dengan operasi
                 openGallery()

                } else {
                    requestPermissions()
                }
            }


        }



    }


    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS.all {
        ContextCompat.checkSelfPermission(baseContext, it) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestPermissions() {
        ActivityCompat.requestPermissions(
            this, REQUIRED_PERMISSIONS, REQUEST_CODE_PERMISSIONS
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            if (allPermissionsGranted()) {
                Toast.makeText(this, "Permissions granted.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Permissions not granted by the user.", Toast.LENGTH_SHORT).show()
                requestPermissions() // Minta izin lagi jika belum diberikan
            }
        }
    }

    private fun openCamera() {
        See.log("open camera")
        Intent(MediaStore.ACTION_IMAGE_CAPTURE).also { takePictureIntent ->
            takePictureIntent.resolveActivity(packageManager)?.also {
                startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE)
            }
        }
    }

    private fun openGallery() {
        Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI).also { pickPictureIntent ->
            pickPictureIntent.type = "image/*"
            startActivityForResult(pickPictureIntent, REQUEST_IMAGE_PICK)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK) {
            when (requestCode) {
                REQUEST_IMAGE_PICK -> {

                    data?.data?.let {
                        val bitmap = decodeUriToBitmap(it)

                        // Resize the image
                        val resizedBitmap = resizeBitmap(bitmap, 800, 800) // Resize to 800x800 or any desired size

                        // Compress the resized image and save to file
                        val compressedFile = compressBitmapToFile(resizedBitmap)

                        // Load the compressed image into the ImageView using Glide
                        Glide.with(this)
                            .load(compressedFile)
                            .into(binding.IvBuktiTranfer)

                        fileName = compressedFile.name

                        fileName = File(it.path!!).name
                        SendImage(id)

                    }
                }
            }
        }
    }

    private fun decodeUriToBitmap(uri: Uri): Bitmap {
        val inputStream = contentResolver.openInputStream(uri)
        return BitmapFactory.decodeStream(inputStream)
    }

    private fun resizeBitmap(bitmap: Bitmap, maxWidth: Int, maxHeight: Int): Bitmap {
        var width = bitmap.width
        var height = bitmap.height

        val ratioBitmap = width.toFloat() / height.toFloat()
        val ratioMax = maxWidth.toFloat() / maxHeight.toFloat()

        if (ratioMax > 1) {
            width = maxWidth
            height = (width / ratioBitmap).toInt()
        } else {
            height = maxHeight
            width = (height * ratioBitmap).toInt()
        }

        return Bitmap.createScaledBitmap(bitmap, width, height, true)
    }

    private fun compressBitmapToFile(bitmap: Bitmap): File {
        val file = File(cacheDir, "compressed_image.jpg")
        val outputStream = FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream) // Adjust quality as needed
        outputStream.flush()
        outputStream.close()
        return file
    }

    private fun handleFileSelection(intentExtras : Bundle) {
        val folder = File(Environment.getExternalStorageDirectory(), "BeliPulsa")
        if (!folder.exists()) folder.mkdir()
        file = File(folder.absolutePath, "BuktiTransfer")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Dexter.withActivity(this)
                .withPermissions(Manifest.permission.READ_MEDIA_IMAGES)
                .withListener(object : MultiplePermissionsListener {
                    override fun onPermissionsChecked(report: MultiplePermissionsReport?) {
                        if (report?.areAllPermissionsGranted() == true) {
//                            startImagePicker(intentExtras)

                            See.log("start image pick on")
                        }
                    }

                    override fun onPermissionRationaleShouldBeShown(
                        permissions: MutableList<PermissionRequest>?,
                        token: PermissionToken?
                    ) {
                        token?.continuePermissionRequest()
                    }
                }).check()
        } else {
            Dexter.withActivity(this)
                .withPermissions(
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                )
                .withListener(object : MultiplePermissionsListener {
                    override fun onPermissionsChecked(report: MultiplePermissionsReport?) {
                        if (report?.areAllPermissionsGranted() == true) {
//                            startImagePicker(intentExtras)
                        }
                    }

                    override fun onPermissionRationaleShouldBeShown(
                        permissions: MutableList<PermissionRequest>?,
                        token: PermissionToken?
                    ) {
                        token?.continuePermissionRequest()
                    }
                }).check()
        }
    }

//    private fun startImagePicker(intent: Bundle) {
//        ImagePicker.with(this)
//            .galleryOnly()
//            .cropSquare()
//            .compress(512)
//            .saveDir(file!!)
//            .maxResultSize(1080, 512)
//            .start { resultCode, data ->
//                if (resultCode == Activity.RESULT_OK) {
//                    data?.data?.let {
//                        Glide.with(this)
//                            .load(it)
//                            .into(binding.IvBuktiTranfer)
//
//                        fileName = File(it.path!!).name
//                        intent.getInt(Cons.id).let { id ->
//                            SendImage(id.toString())
//                        }
//                    }
//                } else if (resultCode == ImagePicker.RESULT_ERROR) {
//                    Toast.makeText(
//                        this,
//                        ImagePicker.getError(data),
//                        Toast.LENGTH_SHORT
//                    ).show()
//                }
//            }
//
//    }


    private fun SendImage(id: Int) {
        val token =
            MyUtil.getPreferencesUtil(this@DetailHistoryActivity)
                .getString(Cons.TOKEN, "").toString()
        val FilePath = "${file}/${fileName}"
        val NameFile = File(FilePath)
        progressDialog.show()

        AndroidNetworking.upload(Cons.URLupload_bukti)
            .addHeaders(Cons.AUTHORIZATION, Cons.Bearer + token)
            .addMultipartFile(Cons.upload,  if (fileName.isNullOrEmpty()) null else NameFile)
            .addMultipartParameter(Cons.id,id.toString())
            .setPriority(Priority.HIGH)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener{
                override fun onResponse(p0: JSONObject?) {
                    progressDialog.dismiss()
                    val json = JSONObject(p0.toString())
                    val apiMessage = json.getInt(Cons.API_STATUS)
                    if (apiMessage.equals(Cons.INT_STATUS)){
                        See.toast(binding.root.context, "Mohon menunggu admin akan segera transfer ke rekening anda.")

                    } else {
                        See.toast(binding.root.context, apiMessage.toString())
                    }

                }

                override fun onError(anError: ANError?) {
                    progressDialog.dismiss()
                    progressDialog?.dismiss()
                    val json = JSONObject(anError?.errorBody)
                    See.log("Result HomeFragment : ${anError?.errorBody}")
                    val apiMessage = json.getString(Cons.API_MESSAGE)
                    if (apiMessage != null) {
                        if (apiMessage.equals(Cons.FORBIDDEN)) {
                            MyUtil.getToken(binding.root.context as Activity)
                        }
                    }
                    See.toast(
                        binding.root.context,
                        "Mohon check Koneksi Internet anda / Hubungi Cs Beli Pulsa"
                    )
                    See.log("onError hitHOme errorCode : ${anError?.errorCode}")
                    See.log("onError hitHOme errorBody : ${anError?.errorBody}")
                    See.log("onError hitHOme errorDetail : ${anError?.errorDetail}")
                }

            })
    }


}