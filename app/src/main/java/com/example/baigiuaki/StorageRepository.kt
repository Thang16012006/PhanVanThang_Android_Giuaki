package com.example.baigiuaki
import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID

class StorageRepository {
    private val storage = FirebaseStorage.getInstance()

    fun uploadImage(imageUri: Uri, onSuccess: (String) -> Unit) {
        val fileName = UUID.randomUUID().toString()
        val ref = storage.reference.child("images/$fileName")

        ref.putFile(imageUri)
            .continueWithTask { task ->
                if (!task.isSuccessful) task.exception?.let { throw it }
                ref.downloadUrl
            }
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onSuccess(task.result.toString()) // Trả về link ảnh để lưu vào Firestore
                }
            }
    }
}