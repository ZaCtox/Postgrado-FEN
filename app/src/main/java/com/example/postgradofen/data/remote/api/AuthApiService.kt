package com.example.postgradofen.data.remote.api

import com.example.postgradofen.data.remote.dto.*
import retrofit2.http.*

interface AuthApiService {
    
    @POST("login")
    suspend fun login(@Body request: LoginRequest): LoginResponse
    
    @GET("user")
    suspend fun getUser(): ApiResponse<UserDto>
    
    @POST("logout")
    suspend fun logout(): ApiResponse<String>
    
    @GET("admin/dashboard")
    suspend fun getAdminDashboard(): ApiResponse<DashboardStatsDto>
    
    // ==================== MAGÍSTERES ====================
    @GET("magisters")
    suspend fun getMagisters(@Query("anio_ingreso") anioIngreso: Int? = null): PaginatedResponse<MagisterDto>
    
    @GET("public/courses/years")
    suspend fun getAvailableYears(): ApiResponse<List<Int>>
    
    // ==================== PERÍODOS ====================
    @GET("periods")
    suspend fun getPeriods(
        @Query("anio") anio: Int? = null,
        @Query("numero") numero: Int? = null,
        @Query("anio_ingreso") anioIngreso: Int? = null,
        @Query("magister_id") magisterId: Int? = null
    ): ApiResponse<PaginatedResponse<PeriodDto>>
    
    @GET("periods/{id}")
    suspend fun getPeriod(@Path("id") id: Int): ApiResponse<PeriodDto>
    
    @POST("periods")
    suspend fun createPeriod(
        @Body request: PeriodCreateRequest
    ): ApiResponse<PeriodDto>
    
    @PUT("periods/{id}")
    suspend fun updatePeriod(
        @Path("id") id: Int,
        @Body request: PeriodUpdateRequest
    ): ApiResponse<PeriodDto>
    
    @DELETE("periods/{id}")
    suspend fun deletePeriod(@Path("id") id: Int): ApiResponse<String>
    
    @GET("magisters/{id}")
    suspend fun getMagister(
        @Path("id") id: Int,
        @Query("anio_ingreso") anioIngreso: Int? = null
    ): MagisterDto  // La API devuelve directamente el objeto, sin wrapper
    
    @POST("magisters")
    suspend fun createMagister(@Body magister: MagisterCreateRequest): MagisterCreateResponse
    
    @PUT("magisters/{id}")
    suspend fun updateMagister(
        @Path("id") id: Int,
        @Body magister: MagisterUpdateRequest
    ): ApiResponse<MagisterDto>
    
    @DELETE("magisters/{id}")
    suspend fun deleteMagister(@Path("id") id: Int): ApiResponse<String>
    
    // ==================== CURSOS ====================
    @GET("courses")
    suspend fun getCourses(): ApiResponse<List<CourseDto>>
    
    @GET("courses/{id}")
    suspend fun getCourse(@Path("id") id: Int): ApiResponse<CourseDto>
    
    @POST("courses")
    suspend fun createCourse(@Body course: CourseCreateRequest): ApiResponse<CourseDto>
    
    @PUT("courses/{id}")
    suspend fun updateCourse(
        @Path("id") id: Int,
        @Body course: CourseUpdateRequest
    ): ApiResponse<CourseDto>
    
    @DELETE("courses/{id}")
    suspend fun deleteCourse(@Path("id") id: Int): ApiResponse<String>
    
    // ==================== SALAS ====================
    @GET("rooms")
    suspend fun getRooms(
        @Query("search") search: String? = null,
        @Query("location") location: String? = null
    ): PaginatedResponse<RoomDto>
    
    @GET("rooms/{id}")
    suspend fun getRoom(@Path("id") id: Int): RoomDto
    
    @POST("rooms")
    suspend fun createRoom(@Body room: RoomCreateRequest): ApiResponse<RoomDto>
    
    @PUT("rooms/{id}")
    suspend fun updateRoom(@Path("id") id: Int, @Body room: RoomUpdateRequest): ApiResponse<RoomDto>
    
    @DELETE("rooms/{id}")
    suspend fun deleteRoom(@Path("id") id: Int): ApiResponse<String>
    
    // ==================== PERSONAL ====================
    @GET("staff")
    suspend fun getStaff(): ApiResponse<PaginatedResponse<StaffAdminDto>>
    
    @GET("staff/{id}")
    suspend fun getStaffMember(@Path("id") id: Int): ApiResponse<StaffAdminDto>
    
    @Multipart
    @POST("staff")
    suspend fun createStaffMember(
        @Part("nombre") nombre: okhttp3.RequestBody,
        @Part("cargo") cargo: okhttp3.RequestBody,
        @Part("telefono") telefono: okhttp3.RequestBody?,
        @Part("anexo") anexo: okhttp3.RequestBody?,
        @Part("email") email: okhttp3.RequestBody?,
        @Part("avatar_color") avatarColor: okhttp3.RequestBody?,
        @Part foto: okhttp3.MultipartBody.Part?
    ): ApiResponse<StaffAdminDto>
    
    @Multipart
    @POST("staff/{id}")
    suspend fun updateStaffMember(
        @Path("id") id: Int,
        @Part("nombre") nombre: okhttp3.RequestBody,
        @Part("cargo") cargo: okhttp3.RequestBody,
        @Part("telefono") telefono: okhttp3.RequestBody?,
        @Part("anexo") anexo: okhttp3.RequestBody?,
        @Part("email") email: okhttp3.RequestBody?,
        @Part("avatar_color") avatarColor: okhttp3.RequestBody?,
        @Part foto: okhttp3.MultipartBody.Part?,
        @Query("_method") method: String = "PUT"
    ): ApiResponse<StaffAdminDto>
    
    @DELETE("staff/{id}")
    suspend fun deleteStaffMember(@Path("id") id: Int): ApiResponse<String>
    
    // ==================== NOVEDADES ====================
    @GET("novedades")
    suspend fun getNovedades(): ApiResponse<PaginatedResponse<NovedadDto>>
    
    @GET("novedades/{id}")
    suspend fun getNovedad(@Path("id") id: Int): ApiResponse<NovedadDto>
    
    @POST("novedades")
    suspend fun createNovedad(@Body novedad: NovedadCreateRequest): ApiResponse<NovedadDto>
    
    @PUT("novedades/{id}")
    suspend fun updateNovedad(@Path("id") id: Int, @Body novedad: NovedadUpdateRequest): ApiResponse<NovedadDto>
    
    @DELETE("novedades/{id}")
    suspend fun deleteNovedad(@Path("id") id: Int): ApiResponse<String>
    
    @GET("novedades-resources")
    suspend fun getNovedadResources(): NovedadResourcesResponse
    
    @GET("novedades-statistics")
    suspend fun getNovedadStatistics(): ApiResponse<NovedadStatsDto>
    
    // ==================== INFORMES ====================
    @GET("informes")
    suspend fun getInformes(
        @Query("search") search: String? = null,
        @Query("tipo") tipo: String? = null,
        @Query("magister_id") magisterId: Int? = null,
        @Query("user_id") userId: Int? = null,
        @Query("per_page") perPage: Int? = null
    ): ApiResponse<PaginatedResponse<InformeDto>>
    
    @GET("informes/{id}")
    suspend fun getInforme(@Path("id") id: Int): ApiResponse<InformeDto>
    
    @Multipart
    @POST("informes")
    suspend fun createInforme(
        @Part("nombre") nombre: okhttp3.RequestBody,
        @Part("tipo") tipo: okhttp3.RequestBody,
        @Part("magister_id") magisterId: okhttp3.RequestBody?,
        @Part archivo: okhttp3.MultipartBody.Part
    ): ApiResponse<InformeDto>
    
    @Multipart
    @POST("informes/{id}")
    suspend fun updateInforme(
        @Path("id") id: Int,
        @Part("nombre") nombre: okhttp3.RequestBody,
        @Part("tipo") tipo: okhttp3.RequestBody,
        @Part("magister_id") magisterId: okhttp3.RequestBody?,
        @Part archivo: okhttp3.MultipartBody.Part?
    ): ApiResponse<InformeDto>
    
    @DELETE("informes/{id}")
    suspend fun deleteInforme(@Path("id") id: Int): ApiResponse<String>
    
    @GET("informes-resources")
    suspend fun getInformeResources(): InformeResourcesDto
    
    @GET("informes/{id}/download")
    @Streaming
    suspend fun downloadInforme(@Path("id") id: Int): okhttp3.ResponseBody
    
    // ==================== EMERGENCIAS ====================
    @GET("emergencies")
    suspend fun getEmergencies(): EmergenciesResponse
    
    @POST("emergencies")
    suspend fun createEmergency(@Body request: EmergencyCreateRequest): EmergencyResponse
    
    @PUT("emergencies/{id}")
    suspend fun updateEmergency(@Path("id") id: Int, @Body request: EmergencyUpdateRequest): EmergencyResponse
    
    @PATCH("emergencies/{id}/deactivate")
    suspend fun deactivateEmergency(@Path("id") id: Int): EmergencyResponse
    
    @DELETE("emergencies/{id}")
    suspend fun deleteEmergency(@Path("id") id: Int): EmergencyResponse
    
    @GET("emergencies/active")
    suspend fun getActiveEmergency(): EmergencyResponse
    
    // ==================== INCIDENCIAS ====================
    @GET("incidents")
    suspend fun getIncidents(
        @Query("search") search: String? = null,
        @Query("estado") estado: String? = null,
        @Query("room_id") roomId: Int? = null,
        @Query("anio") anio: Int? = null,
        @Query("trimestre") trimestre: Int? = null,
        @Query("anio_ingreso") anioIngreso: Int? = null,
        @Query("magister_id") magisterId: Int? = null,
        @Query("historico") historico: Boolean? = null
    ): IncidentsResponse
    
    @GET("incidents/{id}")
    suspend fun getIncident(@Path("id") id: Int): IncidentDto
    
    @Multipart
    @POST("incidents")
    suspend fun createIncident(
        @Part("titulo") titulo: okhttp3.RequestBody,
        @Part("descripcion") descripcion: okhttp3.RequestBody,
        @Part("room_id") roomId: okhttp3.RequestBody,
        @Part("magister_id") magisterId: okhttp3.RequestBody?,
        @Part("nro_ticket") nroTicket: okhttp3.RequestBody?,
        @Part imagen: okhttp3.MultipartBody.Part?
    ): IncidentResponse
    
    @PUT("incidents/{id}")
    suspend fun updateIncident(@Path("id") id: Int, @Body request: IncidentUpdateRequest): IncidentResponse
    
    @DELETE("incidents/{id}")
    suspend fun deleteIncident(@Path("id") id: Int): IncidentResponse
    
    @GET("incidents-statistics")
    suspend fun getIncidentStats(
        @Query("anio") anio: Int? = null,
        @Query("room_id") roomId: Int? = null,
        @Query("estado") estado: String? = null,
        @Query("trimestre") trimestre: Int? = null,
        @Query("anio_ingreso") anioIngreso: Int? = null,
        @Query("magister_id") magisterId: Int? = null,
        @Query("historico") historico: Boolean? = null
    ): IncidentStatsResponse
    
    @GET("rooms")
    suspend fun getRoomsForIncidents(): PaginatedResponse<RoomDto>
    
    @GET("magisters")
    suspend fun getMagistersForIncidents(): PaginatedResponse<MagisterDto>
    
    // ==================== USUARIOS ====================
    @GET("users")
    suspend fun getUsers(
        @Query("search") search: String? = null,
        @Query("rol") rol: String? = null,
        @Query("per_page") perPage: Int? = null
    ): ApiResponse<PaginatedResponse<UserAdminDto>>
    
    @GET("users/{id}")
    suspend fun getUser(@Path("id") id: Int): ApiResponse<UserAdminDto>
    
    @POST("users")
    suspend fun createUser(@Body user: UserCreateRequest): ApiResponse<UserAdminDto>
    
    @PUT("users/{id}")
    suspend fun updateUser(@Path("id") id: Int, @Body user: UserUpdateRequest): ApiResponse<UserAdminDto>
    
    @DELETE("users/{id}")
    suspend fun deleteUser(@Path("id") id: Int): ApiResponse<String>
    
    // ==================== REPORTES DIARIOS ====================
    @GET("daily-reports")
    suspend fun getDailyReports(
        @Query("fecha_desde") fechaDesde: String? = null,
        @Query("fecha_hasta") fechaHasta: String? = null,
        @Query("usuario") usuario: Int? = null,
        @Query("escala_min") escalaMin: Int? = null,
        @Query("escala_max") escalaMax: Int? = null,
        @Query("programa") programa: String? = null,
        @Query("area") area: String? = null,
        @Query("per_page") perPage: Int? = null
    ): ApiResponse<PaginatedResponse<DailyReportDto>>
    
    @GET("daily-reports/{id}")
    suspend fun getDailyReport(@Path("id") id: Int): ApiResponse<DailyReportDto>
    
    @POST("daily-reports")
    suspend fun createDailyReport(@Body report: DailyReportCreateRequest): ApiResponse<DailyReportDto>
    
    @PUT("daily-reports/{id}")
    suspend fun updateDailyReport(@Path("id") id: Int, @Body report: DailyReportUpdateRequest): ApiResponse<DailyReportDto>
    
    @DELETE("daily-reports/{id}")
    suspend fun deleteDailyReport(@Path("id") id: Int): ApiResponse<String>
    
    @GET("daily-reports-resources")
    suspend fun getDailyReportResources(): ApiResponse<DailyReportResourcesDto>
    
    // ==================== CLASES ====================
    @GET("clases")
    suspend fun getClases(
        @Query("anio_ingreso") anioIngreso: Int? = null,
        @Query("anio") anio: Int? = null,
        @Query("trimestre") trimestre: Int? = null,
        @Query("magister") magister: String? = null,
        @Query("room_id") roomId: Int? = null,
        @Query("per_page") perPage: Int? = null
    ): ApiResponse<PaginatedResponse<ClaseDto>>
    
    @GET("clases/simple")
    suspend fun getClasesSimple(
        @Query("page") page: Int? = null,
        @Query("per_page") perPage: Int? = null
    ): ApiResponse<ClaseSimpleResponse>
    
    @GET("clases/{id}")
    suspend fun getClase(@Path("id") id: Int): ApiResponse<ClaseDto>
    
    @POST("clases")
    suspend fun createClase(@Body clase: ClaseCreateRequest): ApiResponse<ClaseDto>
    
    @PUT("clases/{id}")
    suspend fun updateClase(@Path("id") id: Int, @Body clase: ClaseUpdateRequest): ApiResponse<ClaseDto>
    
    @DELETE("clases/{id}")
    suspend fun deleteClase(@Path("id") id: Int): ApiResponse<String>
    
    @GET("clases-resources")
    suspend fun getClaseResources(): ApiResponse<ClaseResourcesDto>
    
    // Analytics
    @GET("analytics")
    suspend fun getAnalytics(
        @Query("mes") mes: Int? = null,
        @Query("anio") anio: Int? = null
    ): AnalyticsResponse
}



