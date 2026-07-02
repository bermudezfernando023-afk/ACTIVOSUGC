package com.example.activosugc.data

import com.example.activosugc.model.Activo
import com.example.activosugc.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.*

object AssetRepository {
    private val _assets = MutableStateFlow<List<Activo>>(
        listOf(
            Activo("1", "Dell OptiPlex 7090", "Computador", "Sede Centro - Lab 1", "Operativo"),
            Activo("2", "MacBook Air M2", "Portátil", "Sede Norte - Aula 204", "En reparación"),
            Activo("3", "iPad Pro 11\"", "Tablet", "Sede Centro - Biblioteca", "Operativo"),
            Activo("4", "Samsung Galaxy S23", "Celular", "Sede Norte - Decanatura", "Operativo"),
            Activo("5", "HP LaserJet Pro", "Impresora", "Sede Centro - Registro", "Dado de baja"),
            Activo("6", "Lenovo ThinkPad", "Portátil", "Sede Norte - Sala Profesores", "Operativo")
        )
    )
    val assets: StateFlow<List<Activo>> = _assets.asStateFlow()

    private val _users = MutableStateFlow<List<Usuario>>(
        listOf(
            Usuario("U1", "Juan Pérez", "Docente", "Facultad de Ingeniería"),
            Usuario("U2", "María García", "Administrativo", "Registro y Control")
        )
    )
    val users: StateFlow<List<Usuario>> = _users.asStateFlow()

    val categoricalTypes = listOf("Computador", "Portátil", "Tablet", "Celular", "Impresora")

    fun addAsset(nombre: String, categoria: String, ubicacion: String, estado: String, imagenUri: String? = null) {
        val newAsset = Activo(
            id = UUID.randomUUID().toString(),
            nombre = nombre,
            categoria = categoria,
            ubicacion = ubicacion,
            estado = estado,
            imagenUri = imagenUri
        )
        _assets.value = _assets.value + newAsset
    }

    fun updateAsset(updatedAsset: Activo) {
        _assets.value = _assets.value.map { if (it.id == updatedAsset.id) updatedAsset else it }
    }

    fun deleteAsset(id: String) {
        _assets.value = _assets.value.filter { it.id != id }
    }

    fun addUser(nombre: String, cargo: String, dependencia: String) {
        val newUser = Usuario(
            id = UUID.randomUUID().toString(),
            nombre = nombre,
            cargo = cargo,
            dependencia = dependencia
        )
        _users.value = _users.value + newUser
    }

    fun assignAssetToUser(assetId: String, userId: String?, signatureUri: String? = null) {
        val currentDate = if (userId != null) {
            SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        } else null

        _assets.value = _assets.value.map { 
            if (it.id == assetId) {
                it.copy(
                    usuarioAsignadoId = userId,
                    fechaAsignacion = currentDate,
                    firmaAsignadoUri = signatureUri
                )
            } else it
        }
    }
}
