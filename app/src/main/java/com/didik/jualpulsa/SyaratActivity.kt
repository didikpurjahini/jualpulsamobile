package com.didik.jualpulsa

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.text.Html
import androidx.appcompat.app.AppCompatActivity
import com.didik.jualpulsa.databinding.ActivitySyaratBinding
import com.didik.jualpulsa.ui.login.LoginActivity
import com.didik.jualpulsa.helper.Cons
import com.didik.jualpulsa.helper.MyUtil
import com.didik.jualpulsa.helper.See
import com.google.firebase.auth.FirebaseAuth


class SyaratActivity : AppCompatActivity() {
    lateinit var binding: ActivitySyaratBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySyaratBinding.inflate(layoutInflater)
//        supportActionBar?.hide()
        setContentView(binding.root)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            binding.TvSyarat.text = Html.fromHtml(
                "<h1>Syarat &amp; Ketentuan Pengguna Aplikasi Jual Pulsa - Convert Pulsa</h1>\n" +
                        "<p>&nbsp;</p>\n" +
                        "<p>Syarat &amp; ketentuan berikut ditetapkan untuk mengatur pemakaian aplikasi yang ditawarkan Jual Pulsa - Convert Pulsa terkait penggunaan aplikasi Jual Pulsa - Convert Pulsa. Pengguna disarankan untuk membaca dengan seksama karena dapat berdampak kepada hak dan kewajiban Pengguna di bawah hukum.</p>\n" +
                        "<p>Dengan menggunakan aplikasi, maka pengguna dianggap telah membaca, memahami dan menyetujui semua isi dalam Syarat &amp; ketentuan. Syarat &amp; ketentuan berikut merupakan bentuk kesepakatan dalam sebuah perjanjian yang sah antara Pengguna dengan Jual Pulsa - Convert Pulsa. Jika pengguna tidak menyetujui salah satu, sebagian, atau seluruh isi Syarat &amp; ketentuan, maka pengguna tidak diperkenankan menggunakan layanan aplikasi Jual Pulsa - Convert Pulsa.</p>\n" +
                        "<p>1.&nbsp; &nbsp; &nbsp;&nbsp;Sumber dan asal &nbsp;harus dari sumber yang jelas dan legal, bukan dari hasil tindak kejahatan/ penipuan/ manipulasi sistem/ pembobolan sistem/ bug sistem/ hecker/ riper kartu kredit dan lainya. Jika diperlukan dan di anggap mencurigakan costumer di wajibkan memberi ID KTP dan data diri pelanggan.</p>\n" +
                        "<p>2.&nbsp; &nbsp; &nbsp;&nbsp;Pihak Jual Pulsa - Convert Pulsa tidak membuka mitra/ agen/ istilah lain yang mengatasnamakan Jual Pulsa - Convert Pulsa dan pihak Jual Pulsa - Convert Pulsa tidak bertanggungjawab atas segala tindakan kejahatan termasuk penipuan yang terjadi diluar aplikasi dan nomor resmi Whatsapp Jual Pulsa - Convert Pulsa. Nomor pihak Jual Pulsa - Convert Pulsa hanya tertera di aplikasi Jual Pulsa - Convert Pulsa.</p>\n" +
                        "<p>Hak Pengguna</p>\n" +
                        "<p>1.&nbsp; &nbsp; &nbsp;&nbsp;Pengguna berhak bertanya, mendapatkan panduan/tatacara convert pulsa, serta pelayanan yang baik dari CS Jual Pulsa - Convert Pulsa</p>\n" +
                        "<p>2.&nbsp; &nbsp; &nbsp;&nbsp;Pengguna berhak memperoleh pembayaran sesuai rate yang sudah ditentukan di aplikasi Jual Pulsa - Convert Pulsa.</p>\n" +
                        "<p>3.&nbsp; &nbsp; &nbsp;&nbsp;Pengguna berhak complain apabila penerimaan dana tidak sesuai dengan perhitugan rate yang sudah dicantumkan.</p>\n" +
                        "<p>Kewajiban Pengguna</p>\n" +
                        "<p>1.&nbsp; &nbsp; &nbsp;&nbsp;Pengguna wajib memberi informasi yang benar sesuai dengan syarat dan ketetentuan yang berlaku.</p>\n" +
                        "<p>2.&nbsp; &nbsp; &nbsp;&nbsp;Pengguna dilarang spam, telfon, mengirim dan membuat bukti palsu, serta melakukan Tindakan penipuan.</p>\n" +
                        "<p>3.&nbsp; &nbsp; &nbsp;&nbsp;Pengguna wajib membaca, memahami, serta mematuhi syarat dan ketentuan ini.</p>\n" +
                        "<p>Hak Jual Pulsa - Convert Pulsa</p>\n" +
                        "<p>1.&nbsp; &nbsp; &nbsp;&nbsp;Jual Pulsa - Convert Pulsa berhak meminta keterangan/ informasi serta berhak membatasi convert &nbsp;apabila terjadi tindakan yang dianggap mencurigakan.</p>\n" +
                        "<p>2.&nbsp; &nbsp; &nbsp;&nbsp;Jual Pulsa - Convert Pulsa berhak mengubah rate sewaktu-waktu sesuai kondisi pasar.</p>\n" +
                        "<p>3.&nbsp; &nbsp; &nbsp;&nbsp;Jual Pulsa - Convert Pulsa berhak mengubah/menambah syarat dan ketentuan tanpa harus memberitahukan kepada pengguna.</p>\n" +
                        "<p>Kewajiban Jual Pulsa - Convert Pulsa</p>\n" +
                        "<p>1.&nbsp; &nbsp; &nbsp;&nbsp;Jual Pulsa - Convert Pulsa wajib memberi jawaban dan atau keterangan atas keluhan konsumen, memberi panduan/tatacara convert pulsa, serta memberi pelayanan yang baik.</p>\n" +
                        "<p>2.&nbsp; &nbsp; &nbsp;&nbsp;Jual Pulsa - Convert Pulsa wajib membayarkan sesuai rate yang sudah ditentukan.</p>\n" +
                        "<p>3.&nbsp; &nbsp; &nbsp;&nbsp;Jual Pulsa - Convert Pulsa wajib memberi keterangan apabila terdapat pembayaran dana yang tidak sesuai dengan rate yang sudah di cantumkan.</p>\n" +
                        "<p>Layanan di Luar Jam Kerja dan Hari Libur.</p>\n" +
                        "<p>Layanan Kami bergantung pada pihak ketiga seperti bank dan perusahaan telekomunikasi. Kami tidak dapat mengontrol kejadian yang berhubungan dengan layanan dari pihak ketiga. Oleh karena itu, Kami tidak dapat bertanggung jawab untuk menjamin keberhasilan atau kecepatan layanan pembayaran di waktu-waktu khusus sebagai berikut :</p>\n" +
                        "<p>1.&nbsp; &nbsp; &nbsp;&nbsp;Waktu di luar jam operasional Jual Pulsa - Convert Pulsa (08.00-23.00 WIB).</p>\n" +
                        "<p>2.&nbsp; &nbsp; &nbsp;&nbsp;Hari-hari di mana kasus &ldquo;Force Majeure&rdquo; terjadi.</p>\n" +
                        "<p>Pembatasan tanggung jawab kami</p>\n" +
                        "<p>1.&nbsp; &nbsp; &nbsp;&nbsp;Masalah yang di sebabkan oleh pengguna menjadi tanggung jawab pengguna sepenuhnya.</p>\n" +
                        "<p>2.&nbsp; &nbsp; &nbsp;&nbsp;Hal hal yang menyebabkan terkendalnya transaksi &nbsp;( gangguan internet, system provider, gangguan sitem Bank, dan bukan Human Error) Jual Pulsa - Convert Pulsa tidak dapat di tuntut secara hukum.</p>\n" +
                        "<p>3.&nbsp; &nbsp; &nbsp;&nbsp;Jual Pulsa - Convert Pulsa tidak bertangguang jawab atas kesalahan pengguna yang mengkibatkan terkendalnya transaksi (salah transfer, salah menulis nomor, salah menulis Rek. Bank dan hal lain).</p>\n" +
                        "<p>4.&nbsp; &nbsp; &nbsp;&nbsp;Perubahan layanan pada provider tidak menjadi kesalahan pada pihak Jual Pulsa - Convert Pulsa jika terjadi perhentian terhadap penyedia jasa layanan transfer pulsa.</p>\n" +
                        "<p>Pelanggaran Terhadap Sayarat dan Ketentuan</p>\n" +
                        "<p>1.&nbsp; &nbsp; &nbsp;&nbsp;Jual Pulsa - Convert Pulsa akan melakukan pemblokiran terhadap akun yang terbukti spam, telpon, atau memberikan bukti palsu.</p>\n" +
                        "<p>2.&nbsp; &nbsp; &nbsp;&nbsp;Jual Pulsa - Convert Pulsa akan memproses secara hukum terhadap tidakan illegal lainnya.</p>\n" +
                        "<p>3.&nbsp; &nbsp; &nbsp;&nbsp;Jual Pulsa - Convert Pulsa akan membawa masalah kepada yang berwajib jika memungkinkan.</p>\n" +
                        "<p>Ketentuan penutup</p>\n" +
                        "<p>Kecuali untuk peran terbatas Kami dalam memproses pembayaran yang Anda izinkan atau ajukan, Kami tidak terlibat dalam transaksi antara Anda, Pengguna lainnya, Bank, atau Pihak Ketiga lainnya.</p>\n" +
                        "<p>Jual Pulsa - Convert Pulsa tidak bekerja sama atau berafiliasi dengan pihak manapun selain yang kami nyatakan secara tegas pada website maupun aplikasi mobile Jual Pulsa - Convert Pulsa. Jika ada pihak lain menggunakan nama Jual Pulsa - Convert Pulsa atau menggunakan rekening bank yang tidak kami sediakan dalam proses pembayaran untuk meminta pembayaran/transfer, Anda TIDAK BOLEH MEMPERCAYAINYA/ MELAKUKANNYA. Kami tidak akan bertanggung jawab jika Anda mempercayai/melakukan pembayaran/transfer atas permintaan dari pihak lain tersebut.</p>\n" +
                        "<p>Semua syarat dan ketentuan di atas bersifat mengikat dan sesuai dengan &nbsp;ketentuan hukum, pelanggan diwajibkan tunduk terhadap syarat dan ketentuan tanpa adanya tanda tangan atau stempel dari kedua pihak.</p> \n \n \n \n" ,
                Html.FROM_HTML_MODE_COMPACT
            )
        } else {
            binding.TvSyarat.text = Html.fromHtml(
                "<H1>Syarat &amp; Ketentuan Pengguna Aplikasi Jual Pulsa - Convert Pulsa</H1>\n" +
                        "<p>&nbsp;</p>\n" +
                        "<p>Syarat &amp; ketentuan berikut ditetapkan untuk mengatur pemakaian aplikasi yang ditawarkan Jual Pulsa - Convert Pulsa terkait penggunaan aplikasi Jual Pulsa - Convert Pulsa. Pengguna disarankan untuk membaca dengan seksama karena dapat berdampak kepada hak dan kewajiban Pengguna di bawah hukum.</p>\n" +
                        "<p>Dengan menggunakan aplikasi, maka pengguna dianggap telah membaca, memahami dan menyetujui semua isi dalam Syarat &amp; ketentuan. Syarat &amp; ketentuan berikut merupakan bentuk kesepakatan dalam sebuah perjanjian yang sah antara Pengguna dengan Jual Pulsa - Convert Pulsa. Jika pengguna tidak menyetujui salah satu, sebagian, atau seluruh isi Syarat &amp; ketentuan, maka pengguna tidak diperkenankan menggunakan layanan aplikasi Jual Pulsa - Convert Pulsa.</p>\n" +
                        "<p>1.&nbsp; &nbsp; &nbsp;&nbsp;Sumber dan asal &nbsp;harus dari sumber yang jelas dan legal, bukan dari hasil tindak kejahatan/ penipuan/ manipulasi sistem/ pembobolan sistem/ bug sistem/ hecker/ riper kartu kredit dan lainya. Jika diperlukan dan di anggap mencurigakan costumer di wajibkan memberi ID KTP dan data diri pelanggan.</p>\n" +
                        "<p>2.&nbsp; &nbsp; &nbsp;&nbsp;Pihak Jual Pulsa - Convert Pulsa tidak membuka mitra/ agen/ istilah lain yang mengatasnamakan Jual Pulsa - Convert Pulsa dan pihak Jual Pulsa - Convert Pulsa tidak bertanggungjawab atas segala tindakan kejahatan termasuk penipuan yang terjadi diluar aplikasi dan nomor resmi Whatsapp Jual Pulsa - Convert Pulsa. Nomor pihak Jual Pulsa - Convert Pulsa hanya tertera di aplikasi Jual Pulsa - Convert Pulsa.</p>\n" +
                        "<p>Hak Pengguna</p>\n" +
                        "<p>1.&nbsp; &nbsp; &nbsp;&nbsp;Pengguna berhak bertanya, mendapatkan panduan/tatacara convert pulsa, serta pelayanan yang baik dari CS Jual Pulsa - Convert Pulsa</p>\n" +
                        "<p>2.&nbsp; &nbsp; &nbsp;&nbsp;Pengguna berhak memperoleh pembayaran sesuai rate yang sudah ditentukan di aplikasi Jual Pulsa - Convert Pulsa.</p>\n" +
                        "<p>3.&nbsp; &nbsp; &nbsp;&nbsp;Pengguna berhak complain apabila penerimaan dana tidak sesuai dengan perhitugan rate yang sudah dicantumkan.</p>\n" +
                        "<p>Kewajiban Pengguna</p>\n" +
                        "<p>1.&nbsp; &nbsp; &nbsp;&nbsp;Pengguna wajib memberi informasi yang benar sesuai dengan syarat dan ketetentuan yang berlaku.</p>\n" +
                        "<p>2.&nbsp; &nbsp; &nbsp;&nbsp;Pengguna dilarang spam, telfon, mengirim dan membuat bukti palsu, serta melakukan Tindakan penipuan.</p>\n" +
                        "<p>3.&nbsp; &nbsp; &nbsp;&nbsp;Pengguna wajib membaca, memahami, serta mematuhi syarat dan ketentuan ini.</p>\n" +
                        "<p>Hak Jual Pulsa - Convert Pulsa</p>\n" +
                        "<p>1.&nbsp; &nbsp; &nbsp;&nbsp;Jual Pulsa - Convert Pulsa berhak meminta keterangan/ informasi serta berhak membatasi convert &nbsp;apabila terjadi tindakan yang dianggap mencurigakan.</p>\n" +
                        "<p>2.&nbsp; &nbsp; &nbsp;&nbsp;Jual Pulsa - Convert Pulsa berhak mengubah rate sewaktu-waktu sesuai kondisi pasar.</p>\n" +
                        "<p>3.&nbsp; &nbsp; &nbsp;&nbsp;Jual Pulsa - Convert Pulsa berhak mengubah/menambah syarat dan ketentuan tanpa harus memberitahukan kepada pengguna.</p>\n" +
                        "<p>Kewajiban Jual Pulsa - Convert Pulsa</p>\n" +
                        "<p>1.&nbsp; &nbsp; &nbsp;&nbsp;Jual Pulsa - Convert Pulsa wajib memberi jawaban dan atau keterangan atas keluhan konsumen, memberi panduan/tatacara convert pulsa, serta memberi pelayanan yang baik.</p>\n" +
                        "<p>2.&nbsp; &nbsp; &nbsp;&nbsp;Jual Pulsa - Convert Pulsa wajib membayarkan sesuai rate yang sudah ditentukan.</p>\n" +
                        "<p>3.&nbsp; &nbsp; &nbsp;&nbsp;Jual Pulsa - Convert Pulsa wajib memberi keterangan apabila terdapat pembayaran dana yang tidak sesuai dengan rate yang sudah di cantumkan.</p>\n" +
                        "<p>Layanan di Luar Jam Kerja dan Hari Libur.</p>\n" +
                        "<p>Layanan Kami bergantung pada pihak ketiga seperti bank dan perusahaan telekomunikasi. Kami tidak dapat mengontrol kejadian yang berhubungan dengan layanan dari pihak ketiga. Oleh karena itu, Kami tidak dapat bertanggung jawab untuk menjamin keberhasilan atau kecepatan layanan pembayaran di waktu-waktu khusus sebagai berikut :</p>\n" +
                        "<p>1.&nbsp; &nbsp; &nbsp;&nbsp;Waktu di luar jam operasional Jual Pulsa - Convert Pulsa (08.00-23.00 WIB).</p>\n" +
                        "<p>2.&nbsp; &nbsp; &nbsp;&nbsp;Hari-hari di mana kasus &ldquo;Force Majeure&rdquo; terjadi.</p>\n" +
                        "<p>Pembatasan tanggung jawab kami</p>\n" +
                        "<p>1.&nbsp; &nbsp; &nbsp;&nbsp;Masalah yang di sebabkan oleh pengguna menjadi tanggung jawab pengguna sepenuhnya.</p>\n" +
                        "<p>2.&nbsp; &nbsp; &nbsp;&nbsp;Hal hal yang menyebabkan terkendalnya transaksi &nbsp;( gangguan internet, system provider, gangguan sitem Bank, dan bukan Human Error) Jual Pulsa - Convert Pulsa tidak dapat di tuntut secara hukum.</p>\n" +
                        "<p>3.&nbsp; &nbsp; &nbsp;&nbsp;Jual Pulsa - Convert Pulsa tidak bertangguang jawab atas kesalahan pengguna yang mengkibatkan terkendalnya transaksi (salah transfer, salah menulis nomor, salah menulis Rek. Bank dan hal lain).</p>\n" +
                        "<p>4.&nbsp; &nbsp; &nbsp;&nbsp;Perubahan layanan pada provider tidak menjadi kesalahan pada pihak Jual Pulsa - Convert Pulsa jika terjadi perhentian terhadap penyedia jasa layanan transfer pulsa.</p>\n" +
                        "<p>Pelanggaran Terhadap Sayarat dan Ketentuan</p>\n" +
                        "<p>1.&nbsp; &nbsp; &nbsp;&nbsp;Jual Pulsa - Convert Pulsa akan melakukan pemblokiran terhadap akun yang terbukti spam, telpon, atau memberikan bukti palsu.</p>\n" +
                        "<p>2.&nbsp; &nbsp; &nbsp;&nbsp;Jual Pulsa - Convert Pulsa akan memproses secara hukum terhadap tidakan illegal lainnya.</p>\n" +
                        "<p>3.&nbsp; &nbsp; &nbsp;&nbsp;Jual Pulsa - Convert Pulsa akan membawa masalah kepada yang berwajib jika memungkinkan.</p>\n" +
                        "<p>Ketentuan penutup</p>\n" +
                        "<p>Kecuali untuk peran terbatas Kami dalam memproses pembayaran yang Anda izinkan atau ajukan, Kami tidak terlibat dalam transaksi antara Anda, Pengguna lainnya, Bank, atau Pihak Ketiga lainnya.</p>\n" +
                        "<p>Jual Pulsa - Convert Pulsa tidak bekerja sama atau berafiliasi dengan pihak manapun selain yang kami nyatakan secara tegas pada website maupun aplikasi mobile Jual Pulsa - Convert Pulsa. Jika ada pihak lain menggunakan nama Jual Pulsa - Convert Pulsa atau menggunakan rekening bank yang tidak kami sediakan dalam proses pembayaran untuk meminta pembayaran/transfer, Anda TIDAK BOLEH MEMPERCAYAINYA/ MELAKUKANNYA. Kami tidak akan bertanggung jawab jika Anda mempercayai/melakukan pembayaran/transfer atas permintaan dari pihak lain tersebut.</p>\n" +
                        "<p>Semua syarat dan ketentuan di atas bersifat mengikat dan sesuai dengan &nbsp;ketentuan hukum, pelanggan diwajibkan tunduk terhadap syarat dan ketentuan tanpa adanya tanda tangan atau stempel dari kedua pihak.</p> \n" +
                        " \n" +
                        " \n" +
                        " \n"
            )
        }

        binding.BtnKonfir.setOnClickListener {
            if (binding.CbKonfir.isChecked) {
                MyUtil.savePreferencesUtil(this, Cons.SETUJU, true)
                val user = FirebaseAuth.getInstance().currentUser
                val user_id = MyUtil.getPreferencesUtil(this).getString(Cons.user_id, "").toString()
                if (user_id.isEmpty()) {
                    val intent = Intent(this, LoginActivity::class.java)
                    startActivity(intent)
                } else {
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                }
                finish()

            } else {
                See.toast(this, "Maaf anda belum centang persetujuan.")
            }
        }

    }
}


