package com.didik.jualpulsa.ui.profil

import android.Manifest
import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.text.InputType
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.JSONObjectRequestListener
import com.bumptech.glide.Glide
import com.didik.jualpulsa.BuildConfig
import com.didik.jualpulsa.R
import com.didik.jualpulsa.databinding.FragmentProfilBinding
import com.didik.jualpulsa.helper.Cons
import com.didik.jualpulsa.helper.MyUtil
import com.didik.jualpulsa.helper.See
import com.didik.jualpulsa.ui.rekening.RekeningActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import com.didik.jualpulsa.ui.login.LoginActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions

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
        binding.tvVersion.text = getString(R.string.app_name) + " Ver. " + BuildConfig.VERSION_NAME


        getProfil()

        binding.llDeleteAccount.setOnClickListener {
            MyUtil.confirmationDialog(
                requireActivity(),
                "Apakah Anda yakin ingin menghapus data Akun ?"
            ) {
                deleteData()
            }
        }



        binding.imgProfile.setOnClickListener {
            val context = requireContext()
            val density = resources.displayMetrics.density
            val padding = (16 * density).toInt()

            val imageView = ImageView(context).apply {
                setImageDrawable(binding.imgProfile.drawable)
                scaleType = ImageView.ScaleType.FIT_CENTER
                adjustViewBounds = true
                minimumHeight = (200 * density).toInt()
                maxHeight = (420 * density).toInt()
            }

            val imageContainer = FrameLayout(context).apply {
                setPadding(padding, padding, padding, padding)
                addView(
                    imageView,
                    FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        Gravity.CENTER
                    )
                )
            }

            val dialog = MaterialAlertDialogBuilder(context)
                .setTitle("Foto Profil")
                .setView(imageContainer)
                .setPositiveButton("Tutup", null)
                .create()

            dialog.setOnShowListener {
                dialog.window?.setBackgroundDrawable(
                    GradientDrawable().apply {
                        setColor(
                            ContextCompat.getColor(context, R.color.white)
                        )
                        cornerRadius = 20 * density
                    }
                )

                dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.apply {
                    setTextColor(
                        ContextCompat.getColor(context, R.color.colorPrimary)
                    )
                }
            }

            dialog.show()
        }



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
            showEditDialog("Nama Lengkap", binding.tvFullName.text.toString(),inputType = InputType.TYPE_CLASS_TEXT) { newValue ->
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
            showEditDialog("Telp", binding.tvPhone.text.toString(),inputType = InputType.TYPE_CLASS_NUMBER) { newValue ->
                updateProfil(telp = newValue)
            }
        }

        // Klik Rekening -> Pindah ke RekeningActivity
        binding.llrekening.setOnClickListener {
            startActivity(Intent(requireContext(), RekeningActivity::class.java))
        }

        // Logout
        binding.btnLogout.setOnClickListener {

            MyUtil.confirmationDialog(requireActivity(),
                " Apakah Anda yakin ingin Logout akun?")
            {
                logout()
            }

        }
    }

    private fun deleteData() {
        val context = requireContext()
        val prefs = MyUtil.getPreferencesUtil(context)
        val url = MyUtil.getPreferencesUtil(context)
            .getString(Cons.base_url, Cons.BASE_URL)
            ?: Cons.BASE_URL
        val token = prefs.getString(Cons.TOKEN, "") ?: ""

        if (token.isBlank()) {
            See.toast(context, "Sesi login tidak ditemukan. Silakan login kembali.")
            clearLocalSession()
            navigateToLogin()
            return
        }

        progressDialog.show()

        AndroidNetworking.delete(url+ "/mobile/auth/account")
            .addHeaders("Authorization", "Bearer $token")
            .addHeaders("Accept", "application/json")
            .setPriority(Priority.HIGH)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener {

                override fun onResponse(response: JSONObject?) {
                    if (!isAdded) return

                    progressDialog.dismiss()

                    val success =
                        response?.optBoolean("success", false) == true ||
                                response?.optInt(Cons.API_STATUS) == 1

                    if (success) {
                        See.toast(context, "Akun berhasil dihapus.")
                        clearLocalSession()
                        navigateToLogin()
                    } else {
                        See.toast(
                            context,
                            response?.optString("message")
                                ?: "Gagal menghapus akun."
                        )
                    }
                }

                override fun onError(anError: ANError?) {
                    if (!isAdded) return

                    progressDialog.dismiss()

                    See.log("Delete account HTTP: ${anError?.response?.code()}")
                    See.log("Delete account error: ${anError?.errorDetail}")

                    val message = try {
                        JSONObject(anError?.errorBody ?: "")
                            .optString("message", "Gagal menghapus akun.")
                    } catch (e: Exception) {
                        "Gagal menghapus akun. Periksa koneksi internet."
                    }

                    See.toast(context, message)
                }
            })
    }

    private fun logout() {
        val context = requireContext()
        val prefs = MyUtil.getPreferencesUtil(context)
        val url = MyUtil.getPreferencesUtil(context)
            .getString(Cons.base_url, Cons.BASE_URL)
            ?: Cons.BASE_URL
        val token = prefs.getString(Cons.TOKEN, "") ?: ""

        if (token.isBlank()) {
            clearLocalSession()
            navigateToLogin()
            return
        }

        progressDialog.show()

        AndroidNetworking.post(url+"/mobile/auth/logout")
            .addHeaders("Authorization", "Bearer $token")
            .addHeaders("Accept", "application/json")
            .setPriority(Priority.HIGH)
            .build()
            .getAsJSONObject(object : JSONObjectRequestListener {

                override fun onResponse(response: JSONObject?) {
                    if (!isAdded) return

                    progressDialog.dismiss()

                    val success =
                        response?.optBoolean("success", false) == true ||
                                response?.optInt(Cons.API_STATUS) == 1

                    if (success) {
                        See.toast(context, "Logout berhasil.")
                    } else {
                        See.log(
                            "Logout server: ${response?.optString("message")}"
                        )
                    }

                    // Logout lokal tetap dilakukan.
                    clearLocalSession()
                    navigateToLogin()
                }

                override fun onError(anError: ANError?) {
                    if (!isAdded) return

                    progressDialog.dismiss()

                    See.log("Logout HTTP: ${anError?.response?.code()}")
                    See.log("Logout error: ${anError?.errorDetail}")

                    // Tetap logout meskipun jaringan bermasalah.
                    clearLocalSession()
                    navigateToLogin()
                }
            })
    }

    private fun clearLocalSession() {
        val context = requireContext()

        MyUtil.deletePreferencesUtil(context, Cons.user_id)
        MyUtil.deletePreferencesUtil(context, Cons.TOKEN)

        FirebaseAuth.getInstance().signOut()

        GoogleSignIn.getClient(
            context,
            GoogleSignInOptions.DEFAULT_SIGN_IN
        ).signOut()
    }

    private fun navigateToLogin() {
        if (!isAdded) return

        val intent = Intent(requireContext(), LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        startActivity(intent)
        requireActivity().finish()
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




    private fun showEditDialog(
        title: String,
        currentValue: String,
        inputType: Int = InputType.TYPE_CLASS_TEXT,
        onSave: (String) -> Unit
    ) {
        val context = requireContext()

        val editText = EditText(context).apply {
            setText(currentValue)
            setTextColor(ContextCompat.getColor(context, R.color.colorPrimaryDark))
            setHintTextColor(ContextCompat.getColor(context, R.color.colorPrimary))
            textSize = 16f
            setPadding(40, 32, 40, 32)
            hint = "Masukkan $title"
            this.inputType = inputType

            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 16f
                setColor(ContextCompat.getColor(context, R.color.white))
                setStroke(
                    2,
                    ContextCompat.getColor(context, R.color.colorPrimary)
                )
            }
        }

        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 12, 24, 8)
            addView(
                editText,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )
        }

        val dialog = AlertDialog.Builder(context)
            .setTitle("Ubah $title")
            .setView(container)
            .setPositiveButton("Simpan", null)
            .setNegativeButton("Batal", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val newValue = editText.text.toString().trim()

                when {
                    newValue.isEmpty() -> {
                        editText.error = "$title tidak boleh kosong"
                    }

                    inputType == InputType.TYPE_CLASS_NUMBER &&
                            newValue.toIntOrNull() == null -> {
                        editText.error = "Masukkan angka yang valid"
                    }

                    else -> {
                        onSave(newValue)
                        dialog.dismiss()
                    }
                }
            }
        }

        dialog.show()
    }





    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
