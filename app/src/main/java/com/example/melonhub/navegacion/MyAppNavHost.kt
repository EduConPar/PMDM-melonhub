package com.example.melonhub.navegacion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.melonhub.model.pelicula
import com.example.melonhub.model.reseña
import com.example.melonhub.ui.screen.AñadirReseña
import com.example.melonhub.ui.screen.DetalleScreen
import com.example.melonhub.ui.screen.HomeScreen
import com.example.melonhub.ui.screen.PeliculaDetalleScreen
import com.example.melonhub.ui.screen.PerfilScreen
import com.example.melonhub.ui.screen.ReseñasScreen
import com.example.melonhub.viewmodel.reseñasViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue

object Rutas {
    const val HOME = "home"
    const val DETALLE = "detalle"
    const val RESEÑAS = "peliculas"
    const val PERFIL = "perfil"
    const val PELICULA = "pelicula"
    const val AÑADIR = "añadir"
    const val EDITAR_RESEÑA = "editar_reseña"

    fun detalleConId(reseñaId: Long) = "$DETALLE/$reseñaId"
    fun peliculaConId(peliculaId: Long) = "$PELICULA/$peliculaId"
    fun editarReseñaConId(reseñaId: Long) = "$EDITAR_RESEÑA/$reseñaId"
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    viewModel: reseñasViewModel = viewModel()
) {

    val reseñasInicio by viewModel.reseñasInicio.collectAsStateWithLifecycle()
    val peliculas by viewModel.listapeliculas.collectAsStateWithLifecycle()
    val reseñasDestacadas by viewModel.reseñasDestacadas.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = Rutas.HOME,
        modifier = modifier
    ) {
        composable(Rutas.HOME) {
            HomeScreen(
                modifier = Modifier,
                reseñas = reseñasInicio,
                onReseñaClick = { navController.navigate(Rutas.detalleConId(it)) },
                onAñadirClick = { navController.navigate(Rutas.AÑADIR) }
            )
        }
        composable(Rutas.RESEÑAS) {
            ReseñasScreen(
                modifier = Modifier,
                peliculas = peliculas,
                onPeliculaClick = { navController.navigate(Rutas.peliculaConId(it)) }
            )
        }
        composable(Rutas.PERFIL) {
            PerfilScreen(
                modifier = Modifier,
                reseñas = reseñasDestacadas,
                onReseñaClick = { navController.navigate(Rutas.detalleConId(it)) }
            )
        }

        composable(
            route = "${Rutas.DETALLE}/{reseñaId}",
            arguments = listOf(navArgument("reseñaId") { type = NavType.LongType })
        ) {
            val id = it.arguments?.getLong("reseñaId") ?: 1L
            DetalleScreen(
                modifier = Modifier,
                reseña = viewModel.buscarReseña(id),
                onEditClick = { navController.navigate(Rutas.editarReseñaConId(id)) }
            )
        }

        composable(
            route = "${Rutas.PELICULA}/{peliculaId}",
            arguments = listOf(navArgument("peliculaId") { type = NavType.LongType })
        ) {
            val id = it.arguments?.getLong("peliculaId") ?: 1L
            PeliculaDetalleScreen(
                modifier = Modifier,
                pelicula = viewModel.buscarPelicula(id),
                onReseñaClick = { reseñaId -> navController.navigate(Rutas.detalleConId(reseñaId)) }
            )
        }

        composable(Rutas.AÑADIR) {
            AñadirReseña(
                modifier = Modifier,
                reseñaInicial = null,
                peliculas = peliculas,
                onSaveClick = { nuevaReseña ->
                    viewModel.agregarReseña(nuevaReseña)
                    navController.popBackStack()
                },
                onCancelarClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = "${Rutas.EDITAR_RESEÑA}/{reseñaId}",
            arguments = listOf(navArgument("reseñaId") { type = NavType.LongType })
        ) {
            val id = it.arguments?.getLong("reseñaId") ?: 1L
            val reseñaAEditar = viewModel.buscarReseña(id)
            AñadirReseña(
                modifier = Modifier,
                reseñaInicial = reseñaAEditar,
                peliculas = peliculas,
                onSaveClick = { reseñaModificada ->
                    viewModel.editarReseña(id, reseñaModificada)
                    navController.popBackStack()
                },
                onCancelarClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
