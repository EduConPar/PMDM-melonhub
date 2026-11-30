package com.example.melonhub.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import com.example.melonhub.model.pelicula
import com.example.melonhub.model.reseña
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.collections.indexOfFirst
import kotlin.collections.maxOfOrNull


class reseñasViewModel : ViewModel() {

    private val p1 = pelicula(1, "Peli 1", 148, null)
    private val p2 = pelicula(2, "Peli 2", 169, null)
    private val p3 = pelicula(3, "Peli 3", 152, null)

    private val r1 = reseña(1, 10.0, "Excelente película, los efectos visuales son increíbles.", pelicula = p1)
    private val r2 = reseña(2, 8.0, "Muy entretenida, aunque el final es algo apresurado.", pelicula = p2)
    private val r3 = reseña(3, 6.0, "Aceptable para pasar el rato.", pelicula = p1)
    private val r4 = reseña(4, 10.0, "Una obra maestra del cine contemporáneo.", pelicula = p3)


    init {
        p1.reseñas = listOf(r1, r3)
        p2.reseñas = listOf(r2)
        p3.reseñas = listOf(r4)
    }


    private val _listaPeliculas = MutableStateFlow<List<pelicula>>(value = listOf(p1,p2,p3))
    val listapeliculas: StateFlow<List<pelicula>> = _listaPeliculas.asStateFlow()

    private val _todasLasReseñas = MutableStateFlow<List<reseña>>(value = listOf(r1,r2,r3,r4))
    val todasLasReseñas: StateFlow<List<reseña>> = _todasLasReseñas.asStateFlow()

    private val _reseñasInicio = MutableStateFlow<List<reseña>>(value = listOf(r1,r2,r4))
    val reseñasInicio: StateFlow<List<reseña>> = _reseñasInicio.asStateFlow()

    private val _reseñasDestacadas = MutableStateFlow<List<reseña>>(value = listOf(r1,r4))
    val reseñasDestacadas: StateFlow<List<reseña>> = _reseñasDestacadas.asStateFlow()


    fun buscarReseña (id: Long): reseña {
        return _todasLasReseñas.value.find { it.id == id } ?: _todasLasReseñas.value.first()
    }

    fun buscarPelicula (id: Long): pelicula {
        return _listaPeliculas.value.find { it.id == id } ?: _listaPeliculas.value.first()
    }


    fun agregarReseña (nuevaReseña: reseña) {
        val tituloBusqueda = nuevaReseña.titulo.trim()
        val peliculasActuales = _listaPeliculas.value.toMutableList()
        var peliculaMatch = peliculasActuales.find { it.titulo.equals(tituloBusqueda, ignoreCase = true) }
        if (peliculaMatch == null) {
            peliculaMatch = pelicula(
                (peliculasActuales.maxOfOrNull { it.id } ?: 0L) + 1L,
                tituloBusqueda,
                nuevaReseña.duracion,
                nuevaReseña.imagen,
                mutableListOf()
            )
            peliculasActuales.add(peliculaMatch)
            _listaPeliculas.value = peliculasActuales
        }

        val reseñaFinal = reseña(
            id = (_todasLasReseñas.value.maxOfOrNull { it.id } ?: 0L) + 1L,
            puntuacion = nuevaReseña.puntuacion,
            descripcion = nuevaReseña.descripcion,
            usuario = nuevaReseña.usuario,
            pelicula = peliculaMatch,
            directTitulo = nuevaReseña.titulo,
            directDuracion = nuevaReseña.duracion,
            directImagen = nuevaReseña.imagen
        )
        peliculaMatch.reseñas.add(reseñaFinal)
        _todasLasReseñas.value += reseñaFinal
        _reseñasInicio.value += reseñaFinal
    }


    fun editarReseña (id: Long, reseñaModificada: reseña) {
        val tituloBusqueda = reseñaModificada.titulo.trim()
        val peliculasActuales = _listaPeliculas.value.toMutableList()
        var peliculaMatch = peliculasActuales.find { it.titulo.equals(tituloBusqueda, ignoreCase = true) }

        if (peliculaMatch == null) {
            peliculaMatch = pelicula(
                (peliculasActuales.maxOfOrNull { it.id } ?: 0L) + 1L,
                tituloBusqueda,
                reseñaModificada.duracion,
                reseñaModificada.imagen,
                mutableListOf()
            )
            peliculasActuales.add(peliculaMatch)
            _listaPeliculas.value = peliculasActuales
        }

        val reseñaFinal = reseña(
            id = id,
            puntuacion = reseñaModificada.puntuacion,
            descripcion = reseñaModificada.descripcion,
            usuario = reseñaModificada.usuario,
            pelicula = peliculaMatch,
            directTitulo = reseñaModificada.titulo,
            directDuracion = reseñaModificada.duracion,
            directImagen = reseñaModificada.imagen
        )

        _todasLasReseñas.value = _todasLasReseñas.value.map { if (it.id == id) reseñaFinal else it}
        _reseñasInicio.value = _reseñasInicio.value.map { if (it.id == id) reseñaFinal else it }
        _reseñasDestacadas.value = _reseñasDestacadas.value.map { if (it.id == id) reseñaFinal else it }

        peliculaMatch.reseñas.removeIf { r -> r.id == id }
        peliculaMatch.reseñas.add(reseñaFinal)
    }

    fun eliminarReseña(id: Long) {
        _todasLasReseñas.value = _todasLasReseñas.value.filter { it.id != id }
        _reseñasInicio.value = _reseñasInicio.value.filter { it.id != id }
        _reseñasDestacadas.value = _reseñasDestacadas.value.filter { it.id != id }

        for (p in _listaPeliculas.value) {
            p.reseñas.removeIf { it.id == id }
        }
    }

}
