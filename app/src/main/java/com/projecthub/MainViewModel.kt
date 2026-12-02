package com.projecthub

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.projecthub.data.AppDb
import com.projecthub.data.Phase
import com.projecthub.data.Project
import com.projecthub.data.Risk
import com.projecthub.data.Task
import com.projecthub.data.TaskStatus
import com.projecthub.data.Templates
import com.projecthub.data.withStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

data class AppState(
    val projects: List<Project> = emptyList(),
    val phases: List<Phase> = emptyList(),
    val tasks: List<Task> = emptyList(),
    val risks: List<Risk> = emptyList()
)

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDb.get(app).dao()
    private val prefs = app.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private val _french = MutableStateFlow(
        prefs.getString("lang", null)?.let { it == "fr" } ?: (Locale.getDefault().language == "fr")
    )
    val french: StateFlow<Boolean> = _french.asStateFlow()

    fun setFrench(value: Boolean) {
        _french.value = value
        prefs.edit().putString("lang", if (value) "fr" else "en").apply()
    }

    val state: StateFlow<AppState> = combine(
        dao.projects(), dao.phases(), dao.tasks(), dao.risks()
    ) { p, ph, t, r -> AppState(p, ph, t, r) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppState())

    fun createProject(p: Project, french: Boolean) {
        viewModelScope.launch {
            val pid = dao.upsertProject(p)
            val defs = Templates.phases(p.template, french)
            val span = maxOf(1L, p.endDate - p.startDate)
            defs.forEachIndexed { i, d ->
                val phaseStart = p.startDate + span * i / defs.size
                val phaseEnd = p.startDate + span * (i + 1) / defs.size
                val phaseId = dao.upsertPhase(Phase(projectId = pid, name = d.name, orderIndex = i))
                dao.upsertTasks(d.deliverables.map {
                    Task(
                        projectId = pid, phaseId = phaseId, title = it,
                        startDate = phaseStart, dueDate = phaseEnd
                    )
                })
            }
        }
    }

    fun updateProject(p: Project) { viewModelScope.launch { dao.upsertProject(p) } }
    fun deleteProject(p: Project) { viewModelScope.launch { dao.deleteProject(p) } }

    fun savePhase(p: Phase) { viewModelScope.launch { dao.upsertPhase(p) } }
    fun deletePhase(p: Phase) { viewModelScope.launch { dao.deletePhase(p) } }

    fun saveTask(t: Task) { viewModelScope.launch { dao.upsertTask(t) } }
    fun deleteTask(t: Task) { viewModelScope.launch { dao.deleteTask(t) } }
    fun moveTask(t: Task, s: TaskStatus) { viewModelScope.launch { dao.upsertTask(t.withStatus(s)) } }

    fun saveRisk(r: Risk) { viewModelScope.launch { dao.upsertRisk(r) } }
    fun deleteRisk(r: Risk) { viewModelScope.launch { dao.deleteRisk(r) } }
}
