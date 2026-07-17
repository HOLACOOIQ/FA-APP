package com.fa.promptgen.network

import org.json.JSONException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** استثناء يحمل كود HTTP ونص الرد الخام، حتى نقدر نميز نوع المشكلة بدقة */
class ApiException(val code: Int, val rawBody: String) :
    Exception("HTTP $code: $rawBody")

object ErrorMapper {

    fun friendlyMessage(e: Throwable, providerNameAr: String): String = when (e) {
        is ApiException -> when (e.code) {
            401, 403 -> "مفتاح API غير صحيح أو منتهي لمزود \"$providerNameAr\". تأكد منه بشاشة الإعدادات."
            404 -> "النموذج أو الرابط غير موجود عند \"$providerNameAr\". تأكد من الرابط/اسم النموذج."
            408 -> "استغرق الطلب وقت طويل بدون رد من \"$providerNameAr\". جرب مرة ثانية."
            429 -> "تجاوزت الحد المجاني المسموح (Rate limit) لمزود \"$providerNameAr\". انتظر شوي أو بدّل مزود من الإعدادات."
            in 500..599 -> "سيرفر \"$providerNameAr\" واجه مشكلة مؤقتة من عندهم. جرب مرة ثانية بعد شوي."
            else -> "خطأ من \"$providerNameAr\" (كود ${e.code})."
        }
        is UnknownHostException -> "ما فيه اتصال انترنت، أو الرابط اللي دخلته غير صحيح."
        is ConnectException -> "تعذر الوصول لسيرفر \"$providerNameAr\". تأكد إنه شغال ومتاح على الشبكة."
        is SocketTimeoutException -> "استغرق الاتصال بـ \"$providerNameAr\" وقت طويل بدون رد. جرب مرة ثانية."
        is JSONException -> "رد \"$providerNameAr\" وصل بصيغة غير متوقعة (ممكن تغيّر بشكل الـ API عندهم)."
        else -> e.message ?: "صار خطأ غير معروف. جرب مرة ثانية."
    }
}
