package com.example.myfirebase.repositori

import com.example.myfirebase.modeldata.Siswa
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.tasks.await

interface RepositorySiswa {

    suspend fun getDataSiswa(): List<Siswa>

    suspend fun postDataSiswa(siswa: Siswa)

    suspend fun getSatuSiswa(id: String): Siswa

    suspend fun editDataSiswa(id: String, siswa: Siswa)

    suspend fun deleteDataSiswa(id: String)
}

class FirebaseRepositorySiswa : RepositorySiswa {

    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("Siswa")

    // Konversi data Firebase ke model Siswa
    private fun DocumentSnapshot.toSiswa(): Siswa {
        return Siswa(
            id = id,
            nama = getString("nama") ?: "",
            alamat = getString("alamat") ?: "",
            telpon = getString("telepon")
                ?: getString("telpon")
                ?: ""
        )
    }

    // READ: Mengambil seluruh data siswa
    override suspend fun getDataSiswa(): List<Siswa> {
        return collection.get().await().documents.map { doc ->
            doc.toSiswa()
        }
    }

    // CREATE: Menambahkan data siswa
    override suspend fun postDataSiswa(siswa: Siswa) {

        val docRef = collection.document()

        val data = hashMapOf(
            "id" to docRef.id,
            "nama" to siswa.nama,
            "alamat" to siswa.alamat,
            "telepon" to siswa.telpon
        )

        docRef.set(data).await()
    }

    // READ: Mengambil satu data siswa
    override suspend fun getSatuSiswa(id: String): Siswa {

        val document = collection.document(id).get().await()

        if (!document.exists()) {
            throw Exception("Data siswa tidak ditemukan")
        }

        return document.toSiswa()
    }

    // UPDATE: Mengubah data siswa
    override suspend fun editDataSiswa(
        id: String,
        siswa: Siswa
    ) {
        val data = mapOf(
            "id" to id,
            "nama" to siswa.nama,
            "alamat" to siswa.alamat,
            "telepon" to siswa.telpon
        )

        collection.document(id).update(data).await()
    }

    // DELETE: Menghapus data siswa
    override suspend fun deleteDataSiswa(id: String) {
        collection.document(id).delete().await()
    }
}