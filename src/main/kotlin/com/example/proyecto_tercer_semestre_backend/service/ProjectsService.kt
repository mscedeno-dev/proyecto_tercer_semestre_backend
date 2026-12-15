package com.example.proyecto_tercer_semestre_backend.service

import com.example.proyecto_tercer_semestre_backend.model.Project
import com.example.proyecto_tercer_semestre_backend.repository.ProjectRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.lang.Exception

@Service
class ProjectsService {
    @Autowired
    lateinit var projectRepository: ProjectRepository

    fun list() :List<Project>{
        return projectRepository.findAll()
    }

    fun save (project: Project):Project{
        return projectRepository.save(project)
    }

    fun getById(id: Int?): Project {
        return projectRepository.findById(id)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "id no existe")
    }

    fun update(project: Project): Project {
        try {
            projectRepository.findById(project.id)
                ?:throw  Exception("id no existe")
            return projectRepository.save(project)
        }
        catch (ex: Exception){
            throw ResponseStatusException(HttpStatus.NOT_FOUND,ex.message)
        }
    }

    fun updateData (project: Project): Project
    {
        try {
            val response= projectRepository.findById(project.id)
                ?:throw Exception("ID no existe")
            response.apply {
                title = project.title
                description = project.description
            }
            return projectRepository.save(response)
        }
        catch (ex: Exception){
            throw ResponseStatusException(HttpStatus.NOT_FOUND,ex.message)
        }
    }

    fun deleteById (id: Int?) {
        try {
            projectRepository.findById(id)
                ?:throw Exception("ID no existe")
            projectRepository.deleteById(id!!)
        }
        catch (ex: Exception){
            throw ResponseStatusException(HttpStatus.NOT_FOUND,ex.message)
        }
    }

}