package ru.fabit.klyanchilka.googleplay

import android.app.Activity
import android.content.Context
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status.*
import com.google.android.play.core.review.ReviewManagerFactory
import ru.fabit.klyanchilka.core.ApplicationRateMe
import ru.fabit.klyanchilka.core.RateMeInfoCallBack

open class GoogleApplicationRateMe(
    private val context: Context,
    private val minTimeMillisForReview: Long = 1000
) : ApplicationRateMe {

    private val manager = ReviewManagerFactory.create(context)

    override fun rateMe(activity: Any, rateMeInfoCallBack: RateMeInfoCallBack) {
        val timeStart = System.currentTimeMillis()
        manager.requestReviewFlow()
            .addOnSuccessListener { reviewInfo ->
                manager.launchReviewFlow(activity as Activity, reviewInfo)
                    .addOnSuccessListener {
                        val timeEnd = System.currentTimeMillis()
                        //По причинам: Исчерпана квота; отзыв уже стоит и т.д.
                        //Google может не показать окно для оценки МП, но при этом вызовется addOnSuccessListener, что пользователь успешно поставил оценку
                        //Поэтому проверяем сколько времени заняла оценка. Если меньше minTimeMillisForReview -> окно для оценки не было показано
                        if (timeEnd - timeStart >= minTimeMillisForReview) {
                            rateMeInfoCallBack.onSuccess()
                        } else {
                            rateMeInfoCallBack.onFailure(ApiException(RESULT_CANCELED))
                        }
                    }
                    .addOnFailureListener { throwable ->
                        rateMeInfoCallBack.onFailure(throwable)
                    }
            }
            .addOnFailureListener { throwable ->
                rateMeInfoCallBack.onFailure(throwable)
            }
    }

    override fun openStore() {
        openStore(context, R.string.klyanchilka_google_url_format, context.packageName)
    }
}