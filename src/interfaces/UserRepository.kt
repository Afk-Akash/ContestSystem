package interfaces

import entity.User

interface UserRepository {
    fun add(user: User)
    fun get(id: String): User
    fun listAll(): List<User>
}