package service

import entity.User
import interfaces.UserRepository

class UserService(private val repo: UserRepository) {
    fun addUser(name: String, department: String): User {
        val u = User(name = name, department = department)
        repo.add(u)
        return u
    }
    fun listUsers(): List<User> = repo.listAll()
}