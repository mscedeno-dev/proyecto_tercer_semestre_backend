package com.example.proyecto_tercer_semestre_backend.Dto

import java.util.Date
data class ProjectDTO(
    val id: Int?,
    val title: String?,
    val estimate: Int?,
    val description: String?,
    val estimatedTime: Date?,
    val workLevel: String?,
    val typeWork: String?,
    val skills:List<SkillDTO>,
    val users: List<UsersDTO>,
)
data class SkillDTO(
    val id: Int?,
    val idProject: Int?,
    val description: String?,
)
data class UsersDTO(
    val id:Int?,
    val fullname:String?,
    val email:String?,
    val contact: String?,
    val states: String?,
    val idProject: Int?,
)