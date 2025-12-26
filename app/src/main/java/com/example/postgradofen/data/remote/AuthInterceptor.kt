package com.example.postgradofen.data.remote

import com.example.postgradofen.data.local.TokenManager
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) : Interceptor {
    
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        
        // Get token from DataStore synchronously (for interceptor)
        val token = runBlocking {
            tokenManager.getToken().firstOrNull()
        }
        
        // If token exists, add it to the request
        val newRequest = if (token != null) {
            request.newBuilder()
                .header("Authorization", "Bearer $token")
                .header("Accept", "application/json")
                .build()
        } else {
            request.newBuilder()
                .header("Accept", "application/json")
                .build()
        }
        
        return chain.proceed(newRequest)
    }
}

