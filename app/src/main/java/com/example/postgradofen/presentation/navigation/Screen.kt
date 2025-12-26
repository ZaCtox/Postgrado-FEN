package com.example.postgradofen.presentation.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Home : Screen("home")
    data object Dashboard : Screen("dashboard")
    data object Calendar : Screen("calendar")
    data object Rooms : Screen("rooms")
    data object RoomsAdmin : Screen("rooms_admin")
    data object Staff : Screen("staff")
    data object StaffAdmin : Screen("staff_admin")
    data object Magisters : Screen("magisters")
    data object Modulos : Screen("modulos")
    data object ModulosPublic : Screen("modulos_public")
    data object Informes : Screen("informes")
    data object InformesAdmin : Screen("informes_admin")
    data object Emergencies : Screen("emergencies")
    data object Incidents : Screen("incidents")
    data object IncidentDetail : Screen("incident_detail/{incidentId}") {
        fun createRoute(incidentId: Int) = "incident_detail/$incidentId"
    }
    data object Profile : Screen("profile")
    data object NovedadesList : Screen("novedades_list")
    data object NovedadesAdmin : Screen("novedades_admin")
    data object UsersAdmin : Screen("users_admin")
    data object DailyReports : Screen("daily_reports")
    data object DailyReportDetail : Screen("daily_report_detail/{reportId}") {
        fun createRoute(reportId: Int) = "daily_report_detail/$reportId"
    }
    data object ClasesAdmin : Screen("clases_admin")
    data object ClaseWizardCreate : Screen("clase_wizard_create")
    data object ClaseWizardEdit : Screen("clase_wizard_edit/{claseId}") {
        fun createRoute(claseId: Int) = "clase_wizard_edit/$claseId"
    }
    data object NovedadDetail : Screen("novedad_detail/{novedadId}") {
        fun createRoute(novedadId: Int) = "novedad_detail/$novedadId"
    }
    data object MagistersList : Screen("magisters_list")
    data object MagisterDetail : Screen("magister_detail/{magisterId}") {
        fun createRoute(magisterId: Int) = "magister_detail/$magisterId"
    }
    data object Periods : Screen("periods")
    data object RoomDetail : Screen("room_detail/{roomId}") {
        fun createRoute(roomId: Int) = "room_detail/$roomId"
    }
    data object Analytics : Screen("analytics")
}
