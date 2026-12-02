package com.projecthub.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

enum class Template(val label: String) {
    HYBRID("Hybrid: APQP + Stage-Gate + Lean + PMBOK"),
    APQP("APQP (5 phases)"),
    STAGE_GATE("Stage-Gate (5 stages)"),
    SIMPLE("Simple (one phase)")
}

enum class TaskStatus(val label: String) {
    TODO("To do"), DOING("Doing"), BLOCKED("Blocked"), DONE("Done")
}

enum class Priority(val label: String) { LOW("Low"), MEDIUM("Medium"), HIGH("High") }

enum class GateDecision(val label: String) {
    PENDING("Pending"), GO("Go"), HOLD("Hold"), RECYCLE("Recycle"), KILL("Kill")
}

/** Lean: value-added vs the 8 wastes (TIMWOODS). */
enum class LeanTag(val label: String) {
    NONE("None"),
    VALUE_ADDED("Value-added"),
    TRANSPORT("Waste: Transport"),
    INVENTORY("Waste: Inventory"),
    MOTION("Waste: Motion"),
    WAITING("Waste: Waiting"),
    OVERPRODUCTION("Waste: Overproduction"),
    OVERPROCESSING("Waste: Over-processing"),
    DEFECTS("Waste: Defects / rework"),
    SKILLS("Waste: Unused talent")
}

class Converters {
    @TypeConverter fun fromTemplate(v: Template): String = v.name
    @TypeConverter fun toTemplate(s: String): Template = Template.valueOf(s)
    @TypeConverter fun fromStatus(v: TaskStatus): String = v.name
    @TypeConverter fun toStatus(s: String): TaskStatus = TaskStatus.valueOf(s)
    @TypeConverter fun fromPriority(v: Priority): String = v.name
    @TypeConverter fun toPriority(s: String): Priority = Priority.valueOf(s)
    @TypeConverter fun fromDecision(v: GateDecision): String = v.name
    @TypeConverter fun toDecision(s: String): GateDecision = GateDecision.valueOf(s)
    @TypeConverter fun fromLean(v: LeanTag): String = v.name
    @TypeConverter fun toLean(s: String): LeanTag = LeanTag.valueOf(s)
}

@Entity(tableName = "projects")
data class Project(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val owner: String = "",
    val template: Template = Template.HYBRID,
    val startDate: Long,
    val endDate: Long
)

@Entity(
    tableName = "phases",
    foreignKeys = [ForeignKey(
        entity = Project::class,
        parentColumns = ["id"],
        childColumns = ["projectId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("projectId")]
)
data class Phase(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val name: String,
    val orderIndex: Int,
    val decision: GateDecision = GateDecision.PENDING,
    val gateNote: String = ""
)

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = Project::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Phase::class,
            parentColumns = ["id"],
            childColumns = ["phaseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("projectId"), Index("phaseId")]
)
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val phaseId: Long,
    val title: String,
    val assignee: String = "",
    val startDate: Long,
    val dueDate: Long,
    val priority: Priority = Priority.MEDIUM,
    val status: TaskStatus = TaskStatus.TODO,
    val progress: Int = 0,
    val leanTag: LeanTag = LeanTag.NONE,
    val notes: String = ""
)

@Entity(
    tableName = "risks",
    foreignKeys = [ForeignKey(
        entity = Project::class,
        parentColumns = ["id"],
        childColumns = ["projectId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("projectId")]
)
data class Risk(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val description: String,
    val probability: Int = 3,
    val impact: Int = 3,
    val owner: String = "",
    val mitigation: String = ""
)

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY id DESC") fun projects(): Flow<List<Project>>
    @Query("SELECT * FROM phases ORDER BY projectId, orderIndex") fun phases(): Flow<List<Phase>>
    @Query("SELECT * FROM tasks") fun tasks(): Flow<List<Task>>
    @Query("SELECT * FROM risks") fun risks(): Flow<List<Risk>>

    @Upsert suspend fun upsertProject(p: Project): Long
    @Upsert suspend fun upsertPhase(p: Phase): Long
    @Upsert suspend fun upsertTask(t: Task): Long
    @Upsert suspend fun upsertTasks(items: List<Task>)
    @Upsert suspend fun upsertRisk(r: Risk): Long

    @Delete suspend fun deleteProject(p: Project)
    @Delete suspend fun deletePhase(p: Phase)
    @Delete suspend fun deleteTask(t: Task)
    @Delete suspend fun deleteRisk(r: Risk)
}

@Database(
    entities = [Project::class, Phase::class, Task::class, Risk::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDb : RoomDatabase() {
    abstract fun dao(): ProjectDao

    companion object {
        @Volatile private var instance: AppDb? = null

        fun get(context: Context): AppDb = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, AppDb::class.java, "projecthub.db"
            ).build().also { instance = it }
        }
    }
}
