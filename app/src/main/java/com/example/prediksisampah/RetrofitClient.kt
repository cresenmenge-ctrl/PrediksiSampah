package com.example.prediksisampah
//code ke sepuluh
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
object RetrofitClient {
    private val log = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    private val client = OkHttpClient.Builder().addInterceptor(log).build()
    val api: ApiService = Retrofit.Builder()
        .baseUrl("https://script.google.com/macros/s/AKfycbygbzEXuKX-ZogYr0syocvctb7BMW3_w-PKehNzmdFwE0BcFU8G4aEWuF_SxdWv1bkbxA/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)
}
//kode ke sepuluh