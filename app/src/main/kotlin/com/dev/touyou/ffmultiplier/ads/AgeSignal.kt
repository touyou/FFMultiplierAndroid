package com.dev.touyou.ffmultiplier.ads

import android.app.Activity
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.android.play.agesignals.AgeSignalsAccessRequest
import com.google.android.play.agesignals.AgeSignalsManagerFactory
import com.google.android.play.agesignals.AgeSignalsRequest
import com.google.android.play.agesignals.ApplicableAgeFeaturesRequest
import com.google.android.play.agesignals.model.AgeSignalsStatus
import com.google.android.play.agesignals.model.ApplicableAgeFeature
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

/**
 * 年齢の範囲の共有が法律で決まっている地域で、18 歳未満と分かった人には広告を出さない。
 * 答えはメモリに持つだけで、保存も送信もしない(広告 SDK にも渡さない)。
 */
object AgeSignal {
    var isKnownMinor by mutableStateOf(false)
        private set

    /** 必要な地域でだけたずねる。ほかの地域・年齢が未確認の人・失敗したときは、今までどおり広告を出す。 */
    suspend fun resolve(activity: Activity) {
        val manager = AgeSignalsManagerFactory.create(activity.applicationContext)
        try {
            val applicable = manager.getApplicableAgeFeatures(ApplicableAgeFeaturesRequest.builder().build()).await()
            if (ApplicableAgeFeature.MANDATORY_SHARING !in applicable.features()) return
            val access = manager
                .requestAgeSignalsAccess(AgeSignalsAccessRequest.builder().setActivity(activity).build())
                .await()
            if (access.ageSignalsStatus() != AgeSignalsStatus.SHARED) return
            isKnownMinor = isMinor(manager.checkAgeSignals(AgeSignalsRequest.builder().build()).await().ageLower())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("AgeSignal", "age signals: ${e.message}")
        }
    }
}

/** 年齢が共有されなかったときは null で届く。 */
internal fun isMinor(ageLower: Int?): Boolean = ageLower != null && ageLower < 18
