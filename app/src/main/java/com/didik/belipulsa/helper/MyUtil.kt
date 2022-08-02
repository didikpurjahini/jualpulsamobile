@file:JvmName("MyUtil")
@file:JvmMultifileClass

package com.didik.belipulsa.helper


import android.R
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
import android.provider.Settings
import android.util.DisplayMetrics
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.core.view.drawToBitmap
import com.didik.belipulsa.SplashActivity
import com.didik.belipulsa.helper.Cons.Companion.TOKEN
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.io.ByteArrayOutputStream
import java.text.NumberFormat
import java.util.*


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

fun numberToCurrency(number: Int): String {
    return NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(number).toString()
        .removeSuffix(",00").replace("Rp", "Rp. ")
}

fun getURLForResource(resourceId: Int): String? {
    //use BuildConfig.APPLICATION_ID instead of R.class.getPackage().getName() if both are not same
    return Uri.parse("android.resource://" + R::class.java.getPackage().name + "/" + resourceId)
        .toString()
}


fun calculateNoOfColumns(
    context: Context,
    columnWidthDp: Float
): Int { // For example columnWidthdp=180
    val displayMetrics: DisplayMetrics = context.getResources().getDisplayMetrics()
    val screenWidthDp = displayMetrics.widthPixels / displayMetrics.density
    return (screenWidthDp / columnWidthDp + 0.5).toInt()
}

fun getDeviceId(activity: Context): String {
    return Settings.Secure.getString(activity.contentResolver, Settings.Secure.ANDROID_ID)
}

/*Fungsi untuk mengatur tombol kembali dan title di toolbar*/


fun getToken(activity: Activity) {

    val token = getPreferencesUtil(activity).getString(Cons.TOKEN, "")

    if (token != null) {
        deletePreferencesUtil(activity, token)
        See.log("token deletePref $token")
        val intent = Intent(activity, SplashActivity::class.java)
        activity.startActivity(intent)
        activity.finish()
    }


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
fun viewToImage(view: View): Bitmap? {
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











