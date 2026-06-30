package com.medatlas.data.mock

import com.medatlas.domain.model.AnatomyModel
import com.medatlas.domain.model.ChatMessage
import com.medatlas.domain.model.Course
import com.medatlas.domain.model.User
import com.medatlas.domain.model.UserProgress

object MockData {
    val demoUser = User("mock-001", "María García", "maria@universidad.edu", "Medicina", "4to")

    val anatomyModels = listOf(
        AnatomyModel("m1", "Sistema Óseo", "SKELETAL", "mock://skeletal.glb", "Esqueleto humano", listOf("Cráneo", "Fémur")),
        AnatomyModel("m2", "Sistema Muscular", "MUSCULAR", "mock://muscular.glb", "Músculos del cuerpo", listOf("Bíceps", "Cuádriceps")),
        AnatomyModel("m3", "Sistema Nervioso", "NERVOUS", "mock://nervous.glb", "Cerebro y nervios", listOf("Nervio radial", "Cerebro")),
        AnatomyModel("m4", "Corazón", "CARDIOVASCULAR", "mock://heart.glb", "Corazón y válvulas", listOf("Aorta", "Ventrículo")),
        AnatomyModel("m5", "Pulmones", "RESPIRATORY", "mock://lungs.glb", "Árbol bronquial", listOf("Lóbulo superior")),
    )

    val courses = listOf(
        Course("c1", "Anatomía Humana I", "Introducción al cuerpo humano", "Dr. Mendoza", 65),
        Course("c2", "Neuroanatomía", "Sistema nervioso", "Dra. Pérez", 30),
    )

    val userProgress = UserProgress("mock-001", 1240, 7, 8.5, listOf("Primera semana", "Quiz perfecto"))

    val chatHistory = listOf(
        ChatMessage("1", "¿Dónde nace el nervio radial?", true, System.currentTimeMillis() - 60_000),
        ChatMessage("2", "Nace del plexo braquial (C5-T1).", false, System.currentTimeMillis() - 30_000),
    )
}
