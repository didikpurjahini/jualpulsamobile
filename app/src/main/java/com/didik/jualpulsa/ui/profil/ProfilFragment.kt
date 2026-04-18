package com.didik.jualpulsa.ui.profil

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
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.JSONObjectRequestListener
import com.bumptech.glide.Glide
import com.didik.jualpulsa.R
import com.didik.jualpulsa.databinding.FragmentProfilBinding
import com.didik.jualpulsa.helper.Cons
import com.didik.jualpulsa.helper.MyUtil
import com.didik.jualpulsa.helper.See
import com.didik.jualpulsa.ui.rekening.RekeningActivity
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

class ProfilFragment : Fragment() {

    private var _binding: FragmentProfilBinding? = null
    private val binding get() = _binding!!
    private lateinit var progressDialog: Dialog
    private var userId: String = ""

    private val REQUEST_CODE_PERMISSIONS = 10
    private val REQUEST_IMAGE_PICK = 2
    private val REQUIRED_PERMISSIONS = mutableListOf(
        Manifest.permission.CAMERA
    ).apply {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }.toTypedArray()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        progressDialog = MyUtil.progressDialog(requireContext())
        userId = MyUtil.getPreferencesUtil(requireContext()).getString("user_id", "") ?: ""
//        userId = "7"

        getProfil()

        // Fitur Edit Foto
        binding.btnEditPhoto.setOnClickListener {
            if (allPermissionsGranted()) {
                openGallery()
            } else {
                requestPermissions()
            }
        }

        // Fitur Edit Nama
        binding.btnEditName.setOnClickListener {
            showEditDialog("Nama Lengkap", binding.tvFullName.text.toString()) { newValue ->
                updateProfil(name = newValue)
            }
        }

        // Fitur Edit Email
        binding.btnEditEmail.setOnClickListener {
            showEditDialog("Email", binding.tvEmail.text.toString()) { newValue ->
                updateProfil(email = newValue)
            }
        }
        binding.btnEditPhone.setOnClickListener {
            showEditDialog("Telp", binding.tvPhone.text.toString()) { newValue ->
                updateProfil(telp = newValue)
            }
        }

        // Klik Rekening -> Pindah ke RekeningActivity
        binding.llrekening.setOnClickListener {
            startActivity(Intent(requireContext(), RekeningActivity::class.java))
        }

        // Logout
        binding.btnLogout.setOnClickListener {
            logout()
        }
    }

    private fun logout() {
        progressDialog.show()
        val url = MyUtil.getPreferencesUtil(requireContext()).getString(Cons.base_url, Cons.BASE_URL)
        val token = MyUtil.getPreferencesUtil(requireContext()).getString(Cons.TOKEN, "")

        AndroidNetworking.post(url + Cons.URLlogout)
            .addHeaders(Cons.AUTHORIZATION, "Bearer $token")
            .setPriority(Priority.HIGH)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener {
                override fun onResponse(response: JSONObject?) {
                    progressDialog.dismiss()
                    if (response != null && response.optInt(Cons.API_STATUS) == 1) {
                        See.toast(requireContext(), "Logout Berhasil")
                        MyUtil.deletePreferencesUtil(requireContext(), Cons.user_id)
                    } else {
                        See.log("Logout Server Gagal: ${response?.optString(Cons.API_MESSAGE)}")
                    }
                    // Apapun responnya, hapus data lokal dan keluar
                    MyUtil.getToken(requireActivity())
                }

                override fun onError(anError: ANError?) {
                    progressDialog.dismiss()
                    See.log("Logout Error: ${anError?.errorDetail}")
                    // Tetap logout di sisi aplikasi jika terjadi error koneksi agar user tidak terjebak
                    MyUtil.getToken(requireActivity())
                }
            })
    }

    private fun getProfil() {
        if (userId.isEmpty()) return
        
        progressDialog.show()
        val url = MyUtil.getPreferencesUtil(requireContext()).getString(Cons.base_url, Cons.BASE_URL)
        val token = MyUtil.getPreferencesUtil(requireContext()).getString(Cons.TOKEN, "")

        AndroidNetworking.post(url + Cons.URLget_profil)
            .addHeaders(Cons.AUTHORIZATION, "Bearer $token")
            .addBodyParameter(Cons.id, userId)
            .setPriority(Priority.HIGH)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener {
                override fun onResponse(response: JSONObject?) {
                    progressDialog.dismiss()
                    if (response != null && response.optInt(Cons.API_STATUS) == 1) {
                        val data = response.optJSONObject("data")
                        data?.let {
                            binding.tvFullName.text = it.optString("name")
                            binding.tvEmail.text = it.optString("email")
                            binding.tvPhone.text = it.optString("telp")
                            
                            val imageUrl = it.optString("foto")
                            Glide.with(this@ProfilFragment)
                                .load(imageUrl)
                                .placeholder(R.drawable.icon)
                                .into(binding.imgProfile)
                        }
                    }
                }

                override fun onError(anError: ANError?) {
                    progressDialog.dismiss()
                    See.log("Get Profil Error: ${anError?.errorDetail}")
                }
            })
    }

    private fun updateProfil(name: String? = null, email: String? = null, file: File? = null, telp: String? = null) {
        progressDialog.show()
        val url = MyUtil.getPreferencesUtil(requireContext()).getString(Cons.base_url, Cons.BASE_URL)
        val token = MyUtil.getPreferencesUtil(requireContext()).getString(Cons.TOKEN, "")

        val request = AndroidNetworking.upload(url + Cons.URLupdate_profil)
            .addHeaders(Cons.AUTHORIZATION, "Bearer $token")
            .addMultipartParameter(Cons.id, userId)
            .addMultipartParameter(Cons.DEVICE, Build.MODEL)

        telp?.let { request.addMultipartParameter("telp",it) }
        name?.let { request.addMultipartParameter("name", it) }
        email?.let { request.addMultipartParameter("email", it) }
        file?.let { request.addMultipartFile("foto", it) }

        request.setPriority(Priority.HIGH)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener {
                override fun onResponse(response: JSONObject?) {
                    progressDialog.dismiss()
                    if (response != null && response.optInt(Cons.API_STATUS) == 1) {
                        See.toast(requireContext(), "Profil berhasil diperbarui")
                        getProfil() // Refresh data
                    } else {
                        See.toast(requireContext(), response?.optString(Cons.API_MESSAGE) ?: "Gagal memperbarui profil")
                    }
                }

                override fun onError(anError: ANError?) {
                    progressDialog.dismiss()
                    See.log("Update Profil Error: ${anError?.errorDetail}")
                    See.toast(requireContext(), "Terjadi kesalahan koneksi")
                }
            })
    }

    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS.all {
        ContextCompat.checkSelfPermission(requireContext(), it) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestPermissions() {
        ActivityCompat.requestPermissions(requireActivity(), REQUIRED_PERMISSIONS, REQUEST_CODE_PERMISSIONS)
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        intent.type = "image/*"
        startActivityForResult(intent, REQUEST_IMAGE_PICK)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK && requestCode == REQUEST_IMAGE_PICK) {
            data?.data?.let { uri ->
                val bitmap = decodeUriToBitmap(uri)
                val resizedBitmap = resizeBitmap(bitmap, 800, 800)
                val compressedFile = compressBitmapToFile(resizedBitmap)
                updateProfil(file = compressedFile)
            }
        }
    }

    private fun decodeUriToBitmap(uri: Uri): Bitmap {
        val inputStream = requireContext().contentResolver.openInputStream(uri)
        return BitmapFactory.decodeStream(inputStream)!!
    }

    private fun resizeBitmap(bitmap: Bitmap, maxWidth: Int, maxHeight: Int): Bitmap {
        var width = bitmap.width
        var height = bitmap.height
        val ratioBitmap = width.toFloat() / height.toFloat()
        if (maxWidth.toFloat() / maxHeight.toFloat() > 1) {
            width = maxWidth
            height = (width / ratioBitmap).toInt()
        } else {
            height = maxHeight
            width = (height * ratioBitmap).toInt()
        }
        return Bitmap.createScaledBitmap(bitmap, width, height, true)
    }

    private fun compressBitmapToFile(bitmap: Bitmap): File {
        val file = File(requireContext().cacheDir, "profile_temp.jpg")
        val outputStream = FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
        outputStream.flush()
        outputStream.close()
        return file
    }

    private fun showEditDialog(title: String, currentValue: String, onSave: (String) -> Unit) {
        val editText = EditText(requireContext())
        editText.setText(currentValue)
        AlertDialog.Builder(requireContext())
            .setTitle("Ubah $title")
            .setView(editText)
            .setPositiveButton("Simpan") { _, _ ->
                val newValue = editText.text.toString()
                if (newValue.isNotEmpty()) onSave(newValue)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
