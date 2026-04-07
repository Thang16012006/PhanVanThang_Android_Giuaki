package com.example.baigiuaki

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class UserRepository {
    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("users")

    // Lấy danh sách user theo thời gian thực (Real-time)
    fun getUsers(): Flow<List<UserAccount>> = callbackFlow {
        val snapshotListener = collection.addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            val users = snapshot?.toObjects(UserAccount::class.java) ?: emptyList()
            trySend(users)
        }
        awaitClose { snapshotListener.remove() }
    }

    // Chức năng Xóa tài khoản
    fun deleteUser(userId: String) {
        if (userId.isEmpty()) return
        collection.document(userId).delete()
            .addOnSuccessListener { Log.d("Firebase", "Xóa thành công: $userId") }
    }

    // Chức năng Thêm tài khoản mới (Đã đưa vào trong class)
    fun addUser(user: UserAccount) {
        // Tự tạo một document mới với ID tự động từ Firebase
        val newDoc = collection.document()
        // Copy dữ liệu user kèm theo cái ID vừa tạo để lưu vào trường 'id' trong Firestore
        val userWithId = user.copy(id = newDoc.id)
        newDoc.set(userWithId)
            .addOnSuccessListener { Log.d("Firebase", "Thêm thành công") }
    }

    // Chức năng Cập nhật tài khoản (Đã đưa vào trong class)
    fun updateUser(user: UserAccount) {
        if (user.id.isNotEmpty()) {
            collection.document(user.id).set(user)
                .addOnSuccessListener { Log.d("Firebase", "Cập nhật thành công") }
        }
    }
}