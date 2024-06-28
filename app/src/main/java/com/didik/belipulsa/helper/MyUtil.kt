@file:JvmName("MyUtil")
@file:JvmMultifileClass

package com.didik.belipulsa.helper



import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.provider.Settings
import android.util.DisplayMetrics
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.core.view.drawToBitmap
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.airbnb.lottie.LottieAnimationView
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.JSONObjectRequestListener
import com.bumptech.glide.Glide
import com.didik.belipulsa.R
import com.didik.belipulsa.SplashActivity
import com.didik.belipulsa.helper.Cons.Companion.TOKEN
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.gson.Gson
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.text.NumberFormat
import java.util.*

class MyUtil  {
    companion object {


        fun progressDialogPopUp(activity: Activity, label : String): Dialog{
            val dialog = Dialog(activity)
            val inflate = LayoutInflater.from(activity).inflate(R.layout.progress_dialog_popup, null)
            dialog.setContentView(inflate)

            val TvClose = inflate.findViewById<TextView>(R.id.TvClose)
            val BtnBatal = inflate.findViewById<ImageView>(R.id.BtnBatal)
            val BtnYa = inflate.findViewById<ImageView>(R.id.BtnYa)
            val TvLabelPopUp = inflate.findViewById<ImageView>(R.id.TvLabelPopUp)








            TvClose.setOnClickListener {
                dialog.dismiss()


            }

            dialog.setCancelable(false)
//            dialog.window!!.setBackgroundDrawable(
//                ColorDrawable(Color.TRANSPARENT))
            return dialog
        }




        fun ImageViewToByteArray(imageView: ImageView): ByteArray {
            val bitmap = imageView.drawToBitmap()
            val stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            val bitmapdata = stream.toByteArray()
            return bitmapdata
        }




        fun numberToCurrency(number: Long): String {
            return NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(number).toString()
                .let { it.substring(0, it.length - 3) }
        }

        /*Fungsi untuk mengconvert ke format uang*/
        fun numberToCurrency(number: Double): String {
            return NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(number).toString()
                .removeSuffix(",00").replace("Rp", "Rp. ")
        }

//fun getDeviceId(activity: Context) : String {
//    return Settings.Secure.getString(activity.contentResolver, Settings.Secure.ANDROID_ID)
//}

        fun  getDeviceId(activity: Context): String {
            return Settings.Secure.getString(activity.contentResolver,Settings.Secure.ANDROID_ID)
        }

        fun numberToCurrency(number: Int): String {
            return NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(number).toString()
                .removeSuffix(",00").replace("Rp", "Rp. ")
        }

        fun getURLForResource(resourceId: Int): String {
            //use BuildConfig.APPLICATION_ID instead of R.class.getPackage().getName() if both are not same
            return Uri.parse("android.resource://" + R::class.java.getPackage().name + "/" + resourceId)
                .toString()
        }


        fun calculateNoOfColumns(
            context: Context,
            columnWidthDp: Float
        ): Int { // For example columnWidthdp=180
            val displayMetrics: DisplayMetrics = context.resources.displayMetrics
            val screenWidthDp = displayMetrics.widthPixels / displayMetrics.density
            return (screenWidthDp / columnWidthDp + 0.5).toInt()
        }



        /*Fungsi untuk mengatur tombol kembali dan title di toolbar*/


        fun getToken(activity: Activity) {

            val token = getPreferencesUtil(activity).getString(TOKEN, "")

            if (token != null) {
                deletePreferencesUtil(activity, token)
                See.log("token deletePref $token")
                val intent = Intent(activity, SplashActivity::class.java)
                activity.startActivity(intent)
                activity.finish()
            }


        }

        fun setToolbar(
            activity: Activity,
            title: String,
            btnBack: ImageButton,
            tvTitle: TextView
        ) {
            btnBack.setOnClickListener {
                activity.onBackPressed()
            }
            tvTitle.setText(title)

        }
        fun getTokenContext(context: Context) {
            val token = getPreferencesUtil(context).getString(TOKEN, "")

            if (token != null) {
                deletePreferencesUtil(context, token)
                See.log("token deletePref $token")
                val intent = Intent(context, SplashActivity::class.java)
                context.startActivity(intent)
                (context as Activity).finish()

            }


        }

        /*Fungsi untuk mengambil screen shoot*/
        fun viewToImage(view: View): Bitmap {
            val returnedBitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(returnedBitmap)
            val bgDrawable = view.background
            if (bgDrawable != null) bgDrawable.draw(canvas) else canvas.drawColor(Color.WHITE)
            view.draw(canvas)
            return returnedBitmap
        }

        fun Activity.hideSoftKeyboard() {
            currentFocus?.let {
                val inputMethodManager =
                    ContextCompat.getSystemService(this, InputMethodManager::class.java)!!
                inputMethodManager.hideSoftInputFromWindow(it.windowToken, 0)

            }
            if (currentFocus is TextInputEditText) {
                (currentFocus as TextInputEditText).clearFocus()
            }
        }

        fun checkInput(input: Any): Boolean {
            var check = false
            if (input is TextInputLayout) {
                if (input.editText?.text.toString().trim().isEmpty()) {
                    check = false
                    input.isErrorEnabled = true
                    input.error = "tidak boleh kosong!"
//            Snackbar.make(input.rootView,"${input.hint} tidak boleh kosong!",Snackbar.LENGTH_SHORT).show()
                } else {
                    check = true
                    input.isErrorEnabled = false
                }
            }
            return check
        }



        fun checkInputUsername(input: Any): Boolean {
            var check = false
            if (input is TextInputLayout) {

                if (input.editText?.text.toString().trim().isEmpty()) {
                    check = false
                    input.error = "Username tidak boleh kosong!"
                } else if (input.editText?.text.toString().length < 5) {
                    check = false
                    input.error = "Username minimal 5 karakter!"
                } else {
                    check = true
                }
                input.isErrorEnabled = !check
            }
            return check
        }

        fun checkInputPassword(input: Any): Boolean {
            var check = false
            if (input is TextInputLayout) {
                if (input.editText?.text.toString().trim().isEmpty()) {
                    check = false
                    input.error = "Password tidak boleh kosong!"
                } else if (input.editText?.text.toString().length < 5) {
                    check = false
                    input.error = "Password minimal 5 karakter!"
                } else {
                    check = true
                }
                input.isErrorEnabled = !check
            }
            return check
        }

        fun savePreferencesUtil(context: Context, namePreferences: String, value: Any): Boolean {
            val preferences = context.getSharedPreferences("prefs", 0)
            val editor = preferences.edit()
            when (value) {
                is Boolean -> {
                    editor.putBoolean(namePreferences, value)
                    editor.apply()
                    return true
                }
                is String -> {
                    editor.putString(namePreferences, value)
                    editor.apply()
                    return true
                }
                is Int -> {
                    editor.putInt(namePreferences, value)
                    editor.apply()
                    return true
                }
                is Long -> {
                    editor.putLong(namePreferences, value)
                    editor.apply()
                    return true
                }
                is Float -> {
                    editor.putFloat(namePreferences, value)
                    editor.apply()
                    return true
                }
                else -> {
                    return false
                }
            }
        }

        fun deletePreferencesUtil(context: Context, value: String): Boolean {
            val preferences = context.getSharedPreferences("prefs", 0)
            val editor = preferences.edit()
            editor.clear()
            editor.remove(value)
            editor.apply()

            return true

        }


        fun getPreferencesUtil(context: Context): SharedPreferences {
            return context.getSharedPreferences("prefs", 0)

        }

        fun progressDialog(context: Context): Dialog {
            val dialog = Dialog(context)
            val inflate = LayoutInflater.from(context).inflate(R.layout.progress_dialog, null)
            dialog.setContentView(inflate)

            dialog.setCancelable(false)
            dialog.window!!.setBackgroundDrawable(
                ColorDrawable(Color.TRANSPARENT)
            )
            return dialog
        }


    }
}













