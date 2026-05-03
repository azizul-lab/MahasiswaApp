package com.example.mahasiswaapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mahasiswaapp.data.Mahasiswa
import com.example.mahasiswaapp.data.MahasiswaDatabaseHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MahasiswaViewModel(application: Application) : AndroidViewModel(application) {

    private val dbHelper = MahasiswaDatabaseHelper(application)

    private val _mahasiswaList = MutableStateFlow<List<Mahasiswa>>(emptyList())
    val mahasiswaList: StateFlow<List<Mahasiswa>> = _mahasiswaList.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Pesan error (misal: NIM duplikat)
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init { loadAll() }

    private fun loadAll() {
        viewModelScope.launch(Dispatchers.IO) {
            _mahasiswaList.value = if (_searchQuery.value.isBlank())
                dbHelper.getAllMahasiswa()
            else
                dbHelper.searchMahasiswa(_searchQuery.value)
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        loadAll()
    }

    // ── CREATE ────────────────────────────────────────────────
    fun addMahasiswa(nim: String, nama: String, jurusan: String, ipk: Double): Boolean {
        val result = dbHelper.insertMahasiswa(
            Mahasiswa(nim = nim.trim(), nama = nama.trim(), jurusan = jurusan.trim(), ipk = ipk)
        )
        return if (result == -1L) {
            _errorMessage.value = "NIM \"$nim\" sudah terdaftar!"
            false
        } else {
            loadAll()
            true
        }
    }

    // ── UPDATE ────────────────────────────────────────────────
    fun updateMahasiswa(mahasiswa: Mahasiswa): Boolean {
        val result = dbHelper.updateMahasiswa(mahasiswa)
        return if (result == 0) {
            _errorMessage.value = "Gagal mengupdate data!"
            false
        } else {
            loadAll()
            true
        }
    }

    // ── DELETE ────────────────────────────────────────────────
    fun deleteMahasiswa(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            dbHelper.deleteMahasiswa(id)
            loadAll()
        }
    }

    fun clearError() { _errorMessage.value = null }
}
