package com.imreading.imreadingapi.controllers

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import com.imreading.imreadingapi.services.UserService
import com.imreading.imreadingapi.config.JwtAuthFilter
import com.imreading.imreadingapi.utils.JwtHandler
import com.imreading.imreadingapi.utils.JwtSession
import com.imreading.imreadingapi.models.CreateUserRequest
import com.imreading.imreadingapi.models.UserDTO
import com.imreading.imreadingapi.models.toUserDTO
import com.imreading.imreadingapi.models.toUsers
import java.util.UUID

@RestController
@RequestMapping("/api/user")
class UserController (
    private val userService: UserService, 
    private val jwtHandler: JwtHandler
) {
    
    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@RequestBody request: CreateUserRequest): UserDTO {
        return userService.createUser(request.toUsers()).toUserDTO()
    }
    
    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    fun login(@RequestBody request: CreateUserRequest): UserDTO {
        
        val email = request.email
        val password = request.password
        
        val user = userService.loginUser(email, password).toUserDTO()
        val jwtToken = jwtHandler.generateToken(user.id!!, user.email)
        
        return user.copy(token = jwtToken)
    }

    @GetMapping("/me")
    @ResponseStatus(HttpStatus.OK)
    fun me(@RequestAttribute(JwtAuthFilter.SESSION) session: JwtSession): UserDTO {
        return userService.getUserById(session.userId).toUserDTO()
    }

    @GetMapping("/")
    @ResponseStatus(HttpStatus.OK)
    fun getById(@RequestParam id: UUID): UserDTO {
        return userService.getUserById(id).toUserDTO()
    }
    
}
