package com.example.post4_1

import AppExecutor
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.post4_1.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var db: DatabaseWarga
    private lateinit var dao: WargaDao
    private lateinit var appExecutors: AppExecutor

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        appExecutors = AppExecutor()
        db = DatabaseWarga.getDatabase(applicationContext)
        dao = db.wargaDao()

        val statusAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item, // DIGANTI DARI R.layout...
            listOf("Belum Menikah", "Menikah", "Cerai")
        )
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) // Opsional
        binding.spStatus.adapter = statusAdapter

        binding.btnSimpan.setOnClickListener {
            val nama = binding.etNama.text.toString().trim()
            val nik = binding.etNik.text.toString().trim()
            val kabupaten = binding.etKabupaten.text.toString().trim()
            val kecamatan = binding.etKecamatan.text.toString().trim()
            val desa = binding.etDesa.text.toString().trim()
            val rt = binding.etRT.text.toString().trim()
            val rw = binding.etRW.text.toString().trim()
            val genderId = binding.rgGender.checkedRadioButtonId
            val status = binding.spStatus.selectedItem.toString()

            if (nama.isEmpty() || nik.isEmpty() || kabupaten.isEmpty() || kecamatan.isEmpty() || desa.isEmpty() || rt.isEmpty() || rw.isEmpty() || genderId == -1) {
                Toast.makeText(this, "Semua kolom harus diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val gender = if (binding.rbLaki.isChecked) "Laki-Laki" else "Perempuan"

            val warga = Warga(0, nama, nik, kabupaten, kecamatan, desa, rt, rw, gender, status)
            appExecutors.diskIO.execute {
                dao.insert(warga)
                appExecutors.mainThread.execute {
                    Toast.makeText(this, "Data warga berhasil disimpan!", Toast.LENGTH_SHORT).show()
                }
            }

            binding.etNama.text.clear()
            binding.etNik.text.clear()
            binding.etKabupaten.text.clear()
            binding.etKecamatan.text.clear()
            binding.etDesa.text.clear()
            binding.etRT.text.clear()
            binding.etRW.text.clear()
            binding.rgGender.clearCheck()
            binding.spStatus.setSelection(0)
        }

        binding.btnReset.setOnClickListener {
            binding.etNama.text.clear()
            binding.etNik.text.clear()
            binding.etKabupaten.text.clear()
            binding.etKecamatan.text.clear()
            binding.etDesa.text.clear()
            binding.etRT.text.clear()
            binding.etRW.text.clear()
            binding.rgGender.clearCheck()
            binding.spStatus.setSelection(0)

            appExecutors.diskIO.execute {
                dao.deleteAll()
                appExecutors.mainThread.execute {
                    Toast.makeText(this, "Semua data warga telah dihapus!", Toast.LENGTH_SHORT).show()
                }
            }
        }


        dao.getAllWarga().observe(this) { list ->
            val adapter = ArrayAdapter(
                this,
                android.R.layout.simple_list_item_1, // DIGANTI DARI R.layout...
                list.map {
                    "${it.nama} (${it.jenisKelamin}) - ${it.statusPernikahan}\nNIK: ${it.nik}\nAlamat: RT ${it.rt}/RW ${it.rw}, ${it.desa}, ${it.kecamatan}, ${it.kabupaten}"
                })
            binding.lvWarga.adapter = adapter
        }
    }
}