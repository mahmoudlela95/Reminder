package com.example.data.remote

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class SurahEditionsResponse(
    val code: Int,
    val status: String,
    val data: List<SurahEditionData>
)

@JsonClass(generateAdapter = true)
data class SurahEditionData(
    val number: Int,
    val name: String,
    val englishName: String,
    val ayahs: List<AyahDto>
)

@JsonClass(generateAdapter = true)
data class AyahDto(
    val number: Int,
    val text: String,
    val numberInSurah: Int
)

@JsonClass(generateAdapter = true)
data class MushafPageResponse(
    val code: Int,
    val status: String,
    val data: MushafPageData
)

@JsonClass(generateAdapter = true)
data class MushafPageData(
    val number: Int,
    val ayahs: List<MushafPageAyahDto>
)

@JsonClass(generateAdapter = true)
data class MushafPageAyahDto(
    val number: Int,
    val text: String,
    val numberInSurah: Int,
    val surah: MushafPageSurahDto
)

@JsonClass(generateAdapter = true)
data class MushafPageSurahDto(
    val number: Int,
    val name: String,
    val englishName: String
)

interface QuranApiService {
    @GET("surah/{number}/editions/quran-uthmani,en.sahih")
    suspend fun getSurahWithTranslation(@Path("number") number: Int): SurahEditionsResponse

    @GET("page/{page}/quran-uthmani")
    suspend fun getMushafPage(@Path("page") page: Int): MushafPageResponse

    companion object {
        private const val BASE_URL = "https://api.alquran.cloud/v1/"

        fun create(): QuranApiService {
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(25, TimeUnit.SECONDS)
                .build()

            val moshi = Moshi.Builder()
                .add(KotlinJsonAdapterFactory())
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(QuranApiService::class.java)
        }
    }
}
