package com.example.activosugc.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.activosugc.data.AssetRepository
import com.example.activosugc.model.Activo
import com.example.activosugc.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class AssetViewModel : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedCategory = MutableStateFlow("Todas")
    val selectedCategory: StateFlow<String> = _selectedCategory

    val filteredAssets: StateFlow<List<Activo>> = combine(
        AssetRepository.assets,
        _searchQuery,
        _selectedCategory
    ) { assets, query, category ->
        assets.filter { activo ->
            val matchesQuery = activo.nombre.contains(query, ignoreCase = true) || 
                               activo.id.contains(query, ignoreCase = true)
            val matchesCategory = category == "Todas" || activo.categoria == category
            matchesQuery && matchesCategory
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val assets: StateFlow<List<Activo>> = AssetRepository.assets
    val users: StateFlow<List<Usuario>> = AssetRepository.users

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onCategoryChange(category: String) {
        _selectedCategory.value = category
    }

    fun addAsset(nombre: String, categoria: String, ubicacion: String, estado: String, imagenUri: String? = null) {
        AssetRepository.addAsset(nombre, categoria, ubicacion, estado, imagenUri)
    }

    fun updateAsset(activo: Activo) {
        AssetRepository.updateAsset(activo)
    }

    fun deleteAsset(id: String) {
        AssetRepository.deleteAsset(id)
    }

    fun addUser(nombre: String, cargo: String, dependencia: String) {
        AssetRepository.addUser(nombre, cargo, dependencia)
    }

    fun assignAssetToUser(assetId: String, userId: String?, signatureUri: String? = null) {
        AssetRepository.assignAssetToUser(assetId, userId, signatureUri)
    }
}
