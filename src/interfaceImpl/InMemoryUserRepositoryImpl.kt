package interfaceImpl

import entity.User
import interfaces.UserRepository
import kotlin.collections.iterator

class InMemoryUserRepositoryImpl : UserRepository {
    private val users = LinkedHashMap<String, User>()
    override fun add(user: User) {
        users[user.id] = user
    }

    override fun get(id: String): User {
        val user = users[id]
        if(user == null) throw RuntimeException("User not found with id :$id")
        return user
    }
    override fun listAll(): List<User> {
        val userList = mutableListOf<User>()
        for(user in users){
            userList.add(user.value)
        }

        return userList
    }
}