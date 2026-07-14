package com.example.myapplication

object ContactManager {
    private val contacts = mutableListOf<Contact>()
    private var nextId = 1

    fun addContact(name: String, phone: String, email: String) {
        contacts.add(Contact(nextId++, name, phone, email))
    }

    fun getAllContacts(): List<Contact> {
        return contacts.toList()
    }

    fun getContactById(id: Int): Contact? {
        return contacts.find { it.id == id }
    }

    fun searchContacts(query: String): List<Contact> {
        if (query.isEmpty()) return getAllContacts()
        return contacts.filter { 
            it.name.contains(query, ignoreCase = true) || 
            it.phone.contains(query) || 
            it.email.contains(query, ignoreCase = true)
        }
    }

    fun deleteContact(id: Int) {
        contacts.removeAll { it.id == id }
    }

    fun getContactCount(): Int {
        return contacts.size
    }
}
