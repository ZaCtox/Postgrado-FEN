package com.example.postgradofen.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.postgradofen.domain.model.Novedad
import com.example.postgradofen.presentation.auth.LoginScreen
import com.example.postgradofen.presentation.calendar.PublicCalendarScreen
import com.example.postgradofen.presentation.dashboard.DashboardScreen
import com.example.postgradofen.presentation.home.PublicHomeScreen
import com.example.postgradofen.presentation.informes.PublicInformesScreen
import com.example.postgradofen.presentation.magisters.PublicMagistersScreen
import com.example.postgradofen.presentation.modulos.ModulosScreen
import com.example.postgradofen.presentation.modulos.PublicModulosScreen
import com.example.postgradofen.presentation.novedades.NovedadDetailScreen
import com.example.postgradofen.presentation.novedades.NovedadesListScreen
import com.example.postgradofen.presentation.profile.ProfileScreen
import com.example.postgradofen.presentation.rooms.PublicRoomScreen
import com.example.postgradofen.presentation.staff.PublicStaffScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Home.route,
    onOpenDrawer: (() -> Unit)? = null
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onBackToPublic = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        
                composable(Screen.Dashboard.route) {
                    DashboardScreen(
                        onNavigateToCalendar = {
                            navController.navigate(Screen.Calendar.route)
                        },
                        onNavigateToRooms = {
                            navController.navigate(Screen.RoomsAdmin.route)
                        },
                        onNavigateToStaff = {
                            navController.navigate(Screen.Staff.route)
                        },
                        onNavigateToMagisters = {
                            navController.navigate(Screen.Magisters.route)
                        },
                        onNavigateToModulos = {
                            navController.navigate(Screen.Modulos.route)
                        },
                        onNavigateToInformes = {
                            navController.navigate(Screen.InformesAdmin.route)
                        },
                        onNavigateToNovedadesList = {
                            navController.navigate(Screen.NovedadesAdmin.route)
                        },
                        onNavigateToNovedadDetail = { novedadId ->
                            navController.navigate(Screen.NovedadDetail.createRoute(novedadId))
                        },
                        onOpenDrawer = onOpenDrawer
                    )
                }
        
                composable(Screen.Home.route) {
                    PublicHomeScreen(
                        onNavigateToCalendar = {
                            navController.navigate(Screen.Calendar.route)
                        },
                        onNavigateToRooms = {
                            navController.navigate(Screen.Rooms.route)
                        },
                        onNavigateToStaff = {
                            navController.navigate(Screen.Staff.route)
                        },
                        onNavigateToMagisters = {
                            navController.navigate(Screen.Magisters.route)
                        },
                        onNavigateToModulos = {
                            navController.navigate(Screen.ModulosPublic.route)
                        },
                        onNavigateToInformes = {
                            navController.navigate(Screen.Informes.route)
                        },
                        onNavigateToNovedadesList = {
                            navController.navigate(Screen.NovedadesList.route)
                        },
                        onNavigateToNovedadDetail = { novedadId ->
                            navController.navigate(Screen.NovedadDetail.createRoute(novedadId))
                        }
                    )
                }
        
        composable(Screen.Calendar.route) {
            PublicCalendarScreen(
                onBackClick = { navController.navigateUp() }
            )
        }
        
        composable(Screen.Rooms.route) {
            PublicRoomScreen(
                onBackClick = { navController.navigateUp() }
            )
        }
        
        composable(Screen.RoomsAdmin.route) {
            com.example.postgradofen.presentation.rooms.RoomScreen(
                onBackClick = { navController.navigateUp() },
                onNavigateToRoomDetail = { roomId ->
                    navController.navigate(Screen.RoomDetail.createRoute(roomId))
                }
            )
        }
        
        composable(Screen.Staff.route) {
            PublicStaffScreen(
                onBackClick = { navController.navigateUp() }
            )
        }
        composable(Screen.StaffAdmin.route) {
            com.example.postgradofen.presentation.staff.AdminStaffScreen(
                onBackClick = { navController.navigateUp() }
            )
        }
        
                composable(Screen.Magisters.route) {
                    PublicMagistersScreen(
                        onBackClick = { navController.navigateUp() }
                    )
                }
                
                // Rutas CRUD de Magísteres
                composable(Screen.MagistersList.route) {
                    com.example.postgradofen.presentation.magisters.MagistersListScreen(
                        onBackClick = { navController.navigateUp() },
                        onMagisterClick = { magister ->
                            navController.navigate(Screen.MagisterDetail.createRoute(magister.id))
                        }
                    )
                }
                
                composable(
                    route = Screen.MagisterDetail.route,
                    arguments = listOf(
                        navArgument("magisterId") { type = NavType.IntType }
                    )
                ) { backStackEntry ->
                    val magisterId = backStackEntry.arguments?.getInt("magisterId") ?: 0
                    com.example.postgradofen.presentation.magisters.MagisterDetailScreen(
                        magisterId = magisterId,
                        onBackClick = { navController.navigateUp() }
                    )
                }
                
                // Módulos Público (solo lectura)
                composable(Screen.ModulosPublic.route) {
                    PublicModulosScreen(
                        onBackClick = { navController.navigateUp() }
                    )
                }
                
                // Módulos Admin (con CRUD)
                composable(Screen.Modulos.route) {
                    ModulosScreen(
                        onBackClick = { navController.navigateUp() },
                        onNavigateToMagisters = {
                            navController.navigate(Screen.MagistersList.route)
                        }
                    )
                }
                
                // Períodos Académicos
                composable(Screen.Periods.route) {
                    com.example.postgradofen.presentation.periods.PeriodsScreen(
                        onBackClick = { navController.navigateUp() }
                    )
                }
                
                composable(Screen.Informes.route) {
                    PublicInformesScreen(
                        onBackClick = { navController.navigateUp() }
                    )
                }
                
                composable(Screen.InformesAdmin.route) {
                    com.example.postgradofen.presentation.informes.AdminInformeScreen(
                        onBackClick = { navController.navigateUp() }
                    )
                }
                
                composable(Screen.Emergencies.route) {
                    com.example.postgradofen.presentation.emergencies.EmergencyScreen(
                        onBackClick = { navController.navigateUp() }
                    )
                }
                
                composable(Screen.Incidents.route) {
                    com.example.postgradofen.presentation.incidents.IncidentScreen(
                        onNavigateToDetail = { incidentId ->
                            navController.navigate(Screen.IncidentDetail.createRoute(incidentId))
                        },
                        onBackClick = { navController.navigateUp() }
                    )
                }
                
                composable(
                    route = Screen.IncidentDetail.route,
                    arguments = listOf(navArgument("incidentId") { type = NavType.IntType })
                ) { backStackEntry ->
                    val incidentId = backStackEntry.arguments?.getInt("incidentId") ?: 0
                    com.example.postgradofen.presentation.incidents.IncidentDetailScreen(
                        incidentId = incidentId,
                        onBackClick = { navController.navigateUp() }
                    )
                }
                
                composable(Screen.Profile.route) {
            ProfileScreen(
                onLoginClick = {
                    navController.navigate(Screen.Login.route)
                },
                onLogoutSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                        popUpTo(Screen.Profile.route) { inclusive = true }
                    }
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        
        // Rutas de novedades
        composable(Screen.NovedadesList.route) {
            NovedadesListScreen(
                onNovedadClick = { novedad ->
                    navController.navigate(Screen.NovedadDetail.createRoute(novedad.id))
                },
                onBackClick = { navController.navigateUp() }
            )
        }
        
        composable(Screen.NovedadesAdmin.route) {
            com.example.postgradofen.presentation.novedades.AdminNovedadScreen(
                onBackClick = { navController.navigateUp() }
            )
        }
        
        composable(Screen.UsersAdmin.route) {
            com.example.postgradofen.presentation.users.AdminUserScreen(
                onBackClick = { navController.navigateUp() }
            )
        }
        
        composable(Screen.DailyReports.route) {
            com.example.postgradofen.presentation.dailyreports.DailyReportsScreen(
                onBackClick = { navController.navigateUp() },
                onReportClick = { reportId ->
                    navController.navigate(Screen.DailyReportDetail.createRoute(reportId))
                }
            )
        }
        
        composable(Screen.DailyReportDetail.route) {
            // For now, we need to pass the report data through a state holder
            // In a real app, you'd fetch it by ID in a ViewModel
            navController.navigateUp() // Placeholder
        }
        
        composable(Screen.ClasesAdmin.route) {
            com.example.postgradofen.presentation.clases.AdminClaseScreen(
                onBackClick = { navController.navigateUp() },
                onNavigateToWizard = { navController.navigate(Screen.ClaseWizardCreate.route) }
            )
        }

        composable(Screen.ClaseWizardCreate.route) {
            com.example.postgradofen.presentation.clases.ClaseWizardScreen(
                claseId = null,
                onFinishSuccess = {
                    navController.popBackStack()
                },
                onBackClick = { navController.navigateUp() }
            )
        }

        composable(Screen.ClaseWizardEdit.route, arguments = listOf(navArgument("claseId") { type = NavType.IntType })) { backStackEntry ->
            val claseId = backStackEntry.arguments?.getInt("claseId")
            com.example.postgradofen.presentation.clases.ClaseWizardScreen(
                claseId = claseId,
                onFinishSuccess = {
                    navController.popBackStack()
                },
                onBackClick = { navController.navigateUp() }
            )
        }
        
        composable(Screen.NovedadDetail.route) {
            val selectedNovedad = com.example.postgradofen.presentation.novedades.NovedadesState.getSelectedNovedad()
            
            if (selectedNovedad != null) {
                NovedadDetailScreen(
                    novedad = selectedNovedad,
                    onBackClick = { 
                        com.example.postgradofen.presentation.novedades.NovedadesState.clearSelection()
                        navController.navigateUp() 
                    }
                )
            } else {
                // Mostrar una novedad de ejemplo si no hay seleccionada
                val novedadEjemplo = com.example.postgradofen.domain.model.Novedad(
                    id = 0,
                    titulo = "Novedad no encontrada",
                    contenido = "La novedad seleccionada no está disponible.",
                    tipo = "error",
                    color = "red",
                    icono = "error",
                    esUrgente = false,
                    magisterId = null,
                    magisterNombre = null,
                    fechaExpiracion = null,
                    acciones = null,
                    userName = null,
                    createdAt = "2025-10-20T00:00:00.000000Z",
                    updatedAt = "2025-10-20T00:00:00.000000Z"
                )
                
                NovedadDetailScreen(
                    novedad = novedadEjemplo,
                    onBackClick = { navController.navigateUp() }
                )
            }
        }
        
        // Room Detail
        composable(
            route = Screen.RoomDetail.route,
            arguments = listOf(navArgument("roomId") { type = NavType.IntType })
        ) { backStackEntry ->
            val roomId = backStackEntry.arguments?.getInt("roomId") ?: 0
            com.example.postgradofen.presentation.rooms.RoomDetailScreen(
                roomId = roomId,
                onBackClick = { navController.navigateUp() }
            )
        }
        
        // Analytics
        composable(Screen.Analytics.route) {
            com.example.postgradofen.presentation.analytics.AnalyticsScreen(
                onBackClick = { navController.navigateUp() }
            )
        }
    }
}


