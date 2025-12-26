package com.example.postgradofen.data.remote.api

import com.example.postgradofen.data.remote.dto.*
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PublicApiService {
    
    @GET("public/events")
    suspend fun getPublicEvents(
        @Query("start") start: String? = null,
        @Query("end") end: String? = null
    ): ApiResponse<List<EventDto>>
    
    @GET("public/rooms")
    suspend fun getPublicRooms(): ApiResponse<List<PublicRoomDto>>
    
    @GET("public/staff")
    suspend fun getPublicStaff(): ApiResponse<List<StaffDto>>
    
    @GET("public/magisters")
    suspend fun getPublicMagisters(): ApiResponse<List<MagisterDto>>
    
    @GET("public/magisters-with-course-count")
    suspend fun getMagistersWithCourseCount(
        @Query("anio_ingreso") anioIngreso: Int? = null
    ): ApiResponse<List<MagisterDto>>
    
    @GET("public/magisters-with-courses")
    suspend fun getMagistersWithCourses(
        @Query("anio_ingreso") anioIngreso: Int? = null
    ): ApiResponse<List<MagisterDto>>
    
    @GET("public/courses/years")
    suspend fun getAvailableYears(): ApiResponse<List<Int>>
    
    @GET("public/magisters/available-years")
    suspend fun getMagisterAvailableYears(): ApiResponse<List<Int>>
    
    @GET("public/courses")
    suspend fun getPublicCourses(
        @Query("anio_ingreso") anioIngreso: Int? = null
    ): ApiResponse<List<CourseDto>>
    
    @GET("public/courses/magister/{magisterId}")
    suspend fun getCoursesByMagister(
        @Path("magisterId") magisterId: Int,
        @Query("anio_ingreso") anioIngreso: Int? = null
    ): ApiResponse<List<CourseDto>>
    
    @GET("public/courses/magister/{magisterId}/paginated")
    suspend fun getCoursesByMagisterPaginated(
        @Path("magisterId") magisterId: Int,
        @Query("anio_ingreso") anioIngreso: Int? = null,
        @Query("per_page") perPage: Int? = 10,
        @Query("page") page: Int? = 1
    ): ApiResponse<List<CourseDto>>
    
    @GET("emergencies/active")
    suspend fun getActiveEmergency(): ApiResponse<EmergencyDto>
    
    @GET("public/informes")
    suspend fun getPublicInformes(
        @Query("search") search: String? = null,
        @Query("tipo") tipo: String? = null,
        @Query("magister_id") magisterId: Int? = null,
        @Query("user_id") userId: Int? = null,
        @Query("per_page") perPage: Int? = null
    ): PublicInformesResponse
    
    @GET("public/informes/{id}")
    suspend fun getPublicInforme(
        @Path("id") id: Int
    ): PublicInformeResponse
    
    @GET("public/informes/{id}/download")
    @retrofit2.http.Streaming
    suspend fun downloadPublicInforme(
        @Path("id") id: Int
    ): okhttp3.ResponseBody
    
    @GET("public/novedades")
    suspend fun getPublicNovedades(
        @Query("search") search: String? = null,
        @Query("tipo") tipo: String? = null,
        @Query("magister_id") magisterId: Int? = null
    ): ApiResponse<List<NovedadDto>>
    
    @GET("public/novedades/{id}")
    suspend fun getPublicNovedad(
        @Path("id") id: Int
    ): ApiResponse<NovedadDto>
}

