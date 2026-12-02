package com.example.splitshare.data

import com.example.splitshare.domain.model.Person

/** In-memory test double for ViewModel tests; avoids needing a real Room database. */
class FakePersonRepository : PersonRepository {

    val people = mutableListOf<Person>()

    override suspend fun findById(id: String): Person? = people.find { it.id == id }

    override suspend fun findByEmail(email: String): Person? =
        people.find { it.email.equals(email.trim(), ignoreCase = true) }
}
