package com.example.project2

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

data class CommunityPost(
    val id: String,
    val name: String,
    val detail: String,
    val description: String,
    val contactName: String,
    val contactPhone: String,
    val createdAt: Long
)

class CommunityRepository {
    private val posts = FirebaseFirestore.getInstance().collection("posts")


    fun observe(): Flow<List<CommunityPost>> = callbackFlow {
        val registration = posts.orderBy("createdAt", Query.Direction.DESCENDING).limit(50)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents.orEmpty().map { d ->
                    CommunityPost(
                        id = d.id,
                        name = d.getString("name").orEmpty(),
                        detail = d.getString("detail").orEmpty(),
                        description = d.getString("description").orEmpty(),
                        contactName = d.getString("contactName").orEmpty(),
                        contactPhone = d.getString("contactPhone").orEmpty(),
                        createdAt = d.getLong("createdAt") ?: 0L
                    )
                }
                trySend(list)
            }
        awaitClose { registration.remove() }
    }


    fun share(r: ReportEntity, onResult: (Boolean) -> Unit) {
        val data = mapOf(
            "name" to r.name,
            "detail" to r.detail,
            "description" to r.description,
            "contactName" to r.contactName,
            "contactPhone" to r.contactPhone,
            "createdAt" to r.createdAt
        )
        posts.document(r.id).set(data)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }
}
