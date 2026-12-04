package com.example.langganandigitaldanpengingattagihan.data.repository

import com.example.langganandigitaldanpengingattagihan.data.model.Subscription
import com.example.langganandigitaldanpengingattagihan.util.DateUtil
import com.example.langganandigitaldanpengingattagihan.util.Resource
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class SubscriptionRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    init {
        // Aktifkan offline persistence agar data tetap bisa dibaca tanpa internet
        try {
            val settings = FirebaseFirestoreSettings.Builder()
                .setPersistenceEnabled(true)
                .build()
            firestore.firestoreSettings = settings
        } catch (_: Exception) {
            // Abaikan jika sudah diinisialisasi sebelumnya
        }
    }

    private fun getSubscriptionCollection(userId: String) =
        firestore.collection("users").document(userId).collection("subscriptions")

    suspend fun addSubscription(subscription: Subscription): Resource<String> {
        return try {
            val docRef = getSubscriptionCollection(subscription.userId).document()
            val newSub = subscription.copy(id = docRef.id)
            docRef.set(newSub).await()
            Resource.Success(docRef.id)
        } catch (e: Exception) {
            Resource.Error("Gagal menambahkan langganan: ${e.localizedMessage}", e)
        }
    }

    fun getSubscriptionsFlow(userId: String): Flow<Resource<List<Subscription>>> = callbackFlow {
        trySend(Resource.Loading)

        val listenerRegistration = getSubscriptionCollection(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error("Gagal memuat langganan: ${error.localizedMessage}", error))
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val subscriptions = mutableListOf<Subscription>()
                    for (doc in snapshot.documents) {
                        val sub = doc.toObject(Subscription::class.java)
                        if (sub != null) {
                            // Rollover tanggal jika tanggal tagihan sudah lewat
                            val remainingDays = DateUtil.getRemainingDays(sub.nextBillingDate)
                            if (remainingDays < 0) {
                                val nextDate = DateUtil.calculateNextBillingDate(sub.nextBillingDate, sub.billingCycle)
                                val updatedSub = sub.copy(nextBillingDate = nextDate)
                                // Update otomatis di Firestore tanpa memicu infinite loop
                                doc.reference.update("nextBillingDate", nextDate)
                                subscriptions.add(updatedSub)
                            } else {
                                subscriptions.add(sub)
                            }
                        }
                    }
                    trySend(Resource.Success(subscriptions))
                }
            }

        awaitClose { listenerRegistration.remove() }
    }

    suspend fun updateSubscription(subscription: Subscription): Resource<Unit> {
        return try {
            getSubscriptionCollection(subscription.userId)
                .document(subscription.id)
                .set(subscription)
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error("Gagal mengalirkan pembaruan: ${e.localizedMessage}", e)
        }
    }

    suspend fun deleteSubscription(subscriptionId: String, userId: String): Resource<Unit> {
        return try {
            getSubscriptionCollection(userId)
                .document(subscriptionId)
                .delete()
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error("Gagal menghapus langganan: ${e.localizedMessage}", e)
        }
    }

    suspend fun toggleSubscriptionStatus(subscriptionId: String, userId: String, isActive: Boolean): Resource<Unit> {
        return try {
            getSubscriptionCollection(userId)
                .document(subscriptionId)
                .update("isActive", isActive)
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error("Gagal mengubah status langganan: ${e.localizedMessage}", e)
        }
    }
}
