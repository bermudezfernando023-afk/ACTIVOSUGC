package com.example.activosugc.model

data class Activo(
    val id: String,
    val nombre: String,
    val categoria: String,
    val ubicacion: String,
    val estado: String,
    val imagenUri: String? = null,
    val usuarioAsignadoId: String? = null,
    val fechaAsignacion: String? = null,
    val firmaAsignadoUri: String? = null
)
