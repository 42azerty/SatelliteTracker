package com.example.satellitetracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.satellitetracker.data.AppDatabase
import com.example.satellitetracker.data.TleEntity
import com.example.satellitetracker.model.SatellitePosition
import com.example.satellitetracker.utils.TleParser
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class MainUiState(
    val tleInput: String = "",
    val satelliteName: String = "",
    val currentPosition: SatellitePosition? = null,
    val savedTles: List<TleEntity> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val tleDao = database.tleDao()
    private val tleParser = TleParser(
        context = getApplication<Application>()
    )

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        loadSavedTles()
    }

    private fun loadSavedTles() {
        viewModelScope.launch {
            tleDao.getAllTles().collect { tles ->
                _uiState.value = _uiState.value.copy(savedTles = tles)
            }
        }
    }

    fun updateTleInput(input: String) {
        _uiState.value = _uiState.value.copy(tleInput = input, errorMessage = null)
    }

    fun updateSatelliteName(name: String) {
        _uiState.value = _uiState.value.copy(satelliteName = name, errorMessage = null)
    }

    fun calculatePosition() {
        val currentState = _uiState.value
        val lines = currentState.tleInput.trim().split("\n")

        if (lines.size < 2) {
            _uiState.value = currentState.copy(errorMessage = "Format TLE invalide. Il faut 2 lignes.")
            return
        }

        val line1 = lines[0].trim()
        val line2 = lines[1].trim()

        if (!tleParser.isValidTleFormat(line1, line2)) {
            _uiState.value = currentState.copy(errorMessage = "Format TLE invalide.")
            return
        }

        _uiState.value = currentState.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            try {
                val tleData = tleParser.parseTle(currentState.satelliteName, line1, line2)
                if (tleData != null) {
                    val position = tleParser.calculateCurrentPosition(tleData, currentState.satelliteName)
                    if (position != null) {
                        _uiState.value = _uiState.value.copy(
                            currentPosition = position,
                            isLoading = false
                        )

                        saveTle(currentState.satelliteName, line1, line2)
                    } else {
                        _uiState.value = _uiState.value.copy(
                            errorMessage = "Impossible de calculer la position",
                            isLoading = false
                        )
                    }
                } else {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Impossible de parser le TLE",
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Erreur: ${e.message}",
                    isLoading = false
                )
            }
        }
    }

    private suspend fun saveTle(satelliteName: String, line1: String, line2: String) {
        try {
            val tleEntity = TleEntity(
                satelliteName = satelliteName,
                line1 = line1,
                line2 = line2
            )
            tleDao.insertTle(tleEntity)
        } catch (e: Exception) {
        }
    }

    fun loadTleFromSaved(tleEntity: TleEntity) {
        _uiState.value = _uiState.value.copy(
            satelliteName = tleEntity.satelliteName,
            tleInput = "${tleEntity.line1}\n${tleEntity.line2}",
            errorMessage = null
        )
    }

    fun loadTleFromFile(content: String) {
        val lines = content.trim().split("\n")
        if (lines.size >= 3) {
            val satelliteName = lines[0].trim()
            val line1 = lines[1].trim()
            val line2 = lines[2].trim()

            _uiState.value = _uiState.value.copy(
                satelliteName = satelliteName,
                tleInput = "$line1\n$line2",
                errorMessage = null
            )
        } else if (lines.size >= 2) {
            val line1 = lines[0].trim()
            val line2 = lines[1].trim()

            _uiState.value = _uiState.value.copy(
                tleInput = "$line1\n$line2",
                errorMessage = null
            )
        } else {
            _uiState.value = _uiState.value.copy(errorMessage = "Format de fichier TLE invalide")
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}