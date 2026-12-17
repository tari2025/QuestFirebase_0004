package com.example.myfirebase.modeldata

data class Siswa(
    val id: String = "",
    val nama: String = "",
    val alamat: String = "",
    val telpon: String = ""
)

data class DetailSiswa(
    val id: String = "",
    val nama: String = "",
    val alamat: String = "",
    val telpon: String = ""
)

fun DetailSiswa.toDataSiswa(): Siswa =
    Siswa(id, nama, alamat, telpon)

fun Siswa.toDetailSiswa(): DetailSiswa =
    DetailSiswa(id, nama, alamat, telpon)

data class UIStateSiswa(
    val detailSiswa: DetailSiswa = DetailSiswa(),
    val isEntryValid: Boolean = false
)

fun Siswa.toUiStateSiswa(
    isEntryValid: Boolean = false
): UIStateSiswa = UIStateSiswa(
    detailSiswa = this.toDetailSiswa(),
    isEntryValid = isEntryValid
)

fun DetailSiswa.isValid(): Boolean {
    return nama.isNotBlank() &&
            alamat.isNotBlank() &&
            telpon.isNotBlank() &&
            telpon.all { it in '0'..'9' }
}

// Menyamakan kedua nama UI State
typealias UiStateSiswa = UIStateSiswa