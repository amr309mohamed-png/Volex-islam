package com.example.data

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class SurahListResponseDto(
    val data: List<SurahSummaryDto>,
)

@JsonClass(generateAdapter = true)
data class SurahSummaryDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val englishNameTranslation: String,
    val numberOfAyahs: Int,
    val revelationType: String,
)

@JsonClass(generateAdapter = true)
data class SurahEditionsResponseDto(
    val data: List<SurahEditionDto>,
)

@JsonClass(generateAdapter = true)
data class SurahEditionDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val englishNameTranslation: String,
    val numberOfAyahs: Int,
    val revelationType: String,
    val ayahs: List<AyahDto>,
)

@JsonClass(generateAdapter = true)
data class AyahDto(
    val numberInSurah: Int,
    val text: String,
)

@JsonClass(generateAdapter = true)
data class ReverseGeocodeDto(
    val city: String? = null,
    val locality: String? = null,
    val countryName: String? = null,
)

interface QuranApiService {
    @GET("surah")
    suspend fun getSurahs(): SurahListResponseDto

    @GET("surah/{number}/editions/quran-uthmani,en.sahih")
    suspend fun getSurahEditions(@Path("number") number: Int): SurahEditionsResponseDto
}

interface GeocodeApiService {
    @GET("reverse-geocode-client")
    suspend fun reverseGeocode(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("localityLanguage") localityLanguage: String,
    ): ReverseGeocodeDto
}

class QuranAndGeoRepository {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val quranApi: QuranApiService = Retrofit.Builder()
        .baseUrl("https://api.alquran.cloud/v1/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(QuranApiService::class.java)

    private val geoApi: GeocodeApiService = Retrofit.Builder()
        .baseUrl("https://api.bigdatacloud.net/data/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(GeocodeApiService::class.java)

    @Volatile
    private var cachedSurahs: List<SurahSummary>? = null
    private val surahCache = ConcurrentHashMap<Int, SurahDetail>()

    suspend fun getSurahs(): Result<List<SurahSummary>> = withContext(Dispatchers.IO) {
        cachedSurahs?.let { return@withContext Result.success(it) }
        runCatching {
            val list = quranApi.getSurahs().data.map { dto ->
                SurahSummary(
                    number = dto.number,
                    name = dto.name,
                    englishName = dto.englishName,
                    englishNameTranslation = dto.englishNameTranslation,
                    numberOfAyahs = dto.numberOfAyahs,
                    revelationType = dto.revelationType,
                )
            }
            cachedSurahs = list
            list
        }
    }

    suspend fun getSurahDetail(number: Int): Result<SurahDetail> = withContext(Dispatchers.IO) {
        surahCache[number]?.let { return@withContext Result.success(it) }
        runCatching {
            val editions = quranApi.getSurahEditions(number).data
            val arEd = editions.first()
            val enEd = editions.getOrNull(1)
            val showBasmala = arEd.number != 1 && arEd.number != 9

            val ayahs = arEd.ayahs.mapIndexed { idx, ayah ->
                var arText = ayah.text
                if (showBasmala && idx == 0) {
                    val words = arText.trim().split(" ")
                    if (words.size > 4 && words[0].startsWith("بِسْمِ")) {
                        arText = words.drop(4).joinToString(" ")
                    }
                }
                AyahItem(
                    numberInSurah = ayah.numberInSurah,
                    arabicText = arText,
                    englishText = enEd?.ayahs?.getOrNull(idx)?.text.orEmpty(),
                )
            }
            val detail = SurahDetail(
                summary = SurahSummary(
                    number = arEd.number,
                    name = arEd.name,
                    englishName = arEd.englishName,
                    englishNameTranslation = arEd.englishNameTranslation,
                    numberOfAyahs = arEd.numberOfAyahs,
                    revelationType = arEd.revelationType,
                ),
                showBasmala = showBasmala,
                ayahs = ayahs,
            )
            surahCache[number] = detail
            detail
        }
    }

    suspend fun reverseGeocodeBilingual(lat: Double, lng: Double): Pair<String, String> =
        withContext(Dispatchers.IO) {
            coroutineScope {
                val arDef = async {
                    runCatching {
                        val dto = geoApi.reverseGeocode(lat, lng, "ar")
                        listOfNotNull(
                            dto.city?.takeIf { it.isNotBlank() } ?: dto.locality?.takeIf { it.isNotBlank() },
                            dto.countryName?.takeIf { it.isNotBlank() },
                        ).joinToString("، ")
                    }.getOrDefault("")
                }
                val enDef = async {
                    runCatching {
                        val dto = geoApi.reverseGeocode(lat, lng, "en")
                        listOfNotNull(
                            dto.city?.takeIf { it.isNotBlank() } ?: dto.locality?.takeIf { it.isNotBlank() },
                            dto.countryName?.takeIf { it.isNotBlank() },
                        ).joinToString(", ")
                    }.getOrDefault("")
                }
                arDef.await() to enDef.await()
            }
        }
}
