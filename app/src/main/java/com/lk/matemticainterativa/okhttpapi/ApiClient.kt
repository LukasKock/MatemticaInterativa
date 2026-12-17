package com.lk.matemticainterativa.okhttpapi

import com.google.gson.Gson
import com.lk.matemticainterativa.data.local.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

object ApiClient {
//    private val client = OkHttpClient()
    var timeOut: Int = 100 //testing - 100.000ms
    private val client: OkHttpClient = OkHttpClient().newBuilder()
        .connectTimeout(timeOut.toLong(), TimeUnit.SECONDS)
        .readTimeout(timeOut.toLong(), TimeUnit.SECONDS)
        .writeTimeout(timeOut.toLong(), TimeUnit.SECONDS)
        .build() //for testing - bigger Timeout

        private const val BASE_URL = "http://172.31.44.95:3000" //rede prefeitura
//    private const val BASE_URL = "http://192.168.0.78:3000" //casa
//    private const val BASE_URL = "http://10.173.218.74:3000" //android USB anchor

    suspend fun getUsers(): List<User> = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("$BASE_URL/users")
            .build()

        client.newCall(request).execute().use { response ->
            val body = response.body?.string() ?: "[]"
            Gson().fromJson(body, Array<User>::class.java).toList()
        }
    }

    fun createUser(user: User, password: String): Result<User> {
        return try {
            val json = Gson().toJson(
                mapOf(
                    "id" to user.id.toString(),
                    "username" to user.username,
                    "email" to user.email,
                    "password" to password
                )
            )
            val body = json.toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url("$BASE_URL/users")
                .post(body)
                .build()

            client.newCall(request).execute().use {response ->
                val responseBody = response.body?.string() //DON'T CONFUSE .string() with .toString()!!
                if(response.isSuccessful && responseBody != null){
                    val user = Gson().fromJson(responseBody, User::class.java)
                    Result.success(user)
                }
                else {
                    Result.failure(
                        if(response.code == 409){
                            Exception("Usuário ou email já registrado")
                        } else
                        Exception("Erro com o servidor")
                    )
                }
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Não foi possível se conectar com o servidor")
            )
        }
    }
    fun loginUser(username: String, email: String, password: String): Result<User> {
        return try {
            val json = Gson().toJson(
                mapOf("username" to username, "email" to email, "password" to password)
            )
            val body = json.toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url("$BASE_URL/login")
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                val responseBody = response.body?.string() //DON'T CONFUSE .string() with .toString()!!
                if(response.isSuccessful && responseBody != null){
                    val user = Gson().fromJson(responseBody, User::class.java)
                    Result.success(user)
                }
                else {
                    Result.failure(
                        if(response.code == 401){
                            Exception("Usuário ou senha inválidos")
                        } else
                        Exception("Não foi possível realizar o login: código de erro: ${response.code}")
                    )
                }
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Não foi possível se conectar")
            )
        }
    }
}
