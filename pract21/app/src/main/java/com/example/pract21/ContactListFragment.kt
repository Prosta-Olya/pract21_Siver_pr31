package com.example.pract21

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pract21.databinding.FragmentContactListBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.example.pract21.Contact
import com.example.pract21.UserData


class ContactListFragment : Fragment() {

    private var _binding: FragmentContactListBinding? = null
    private val binding get() = _binding!!
    private val contactList = mutableListOf<Contact>()
    private lateinit var adapter: ContactAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentContactListBinding.inflate(inflater, container, false)
        return _binding!!.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = ContactAdapter(contactList)
        binding.rvContacts.layoutManager = LinearLayoutManager(context)
        binding.rvContacts.adapter = adapter

        loadCurrentUserContacts()

        binding.btnAdd.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, AddContactFragment())
                .addToBackStack(null)
                .commit()
        }

        binding.btnLogout.setOnClickListener {
            requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
                .edit()
                .remove("current_user")
                .apply()
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, LoginFragment())
                .commit()
        }
    }

    private fun loadCurrentUserContacts() {
        val prefs = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val currentUser = prefs.getString("current_user", null) ?: return
        val usersJson = prefs.getString("users", "{}")

        try {
            val type = object : TypeToken<MutableMap<String, UserData>>() {}.type
            val users = Gson().fromJson<MutableMap<String, UserData>>(usersJson, type) ?: mutableMapOf()
            val userData = users[currentUser]
            contactList.clear()
            contactList.addAll(userData?.contacts ?: emptyList())
            adapter.notifyDataSetChanged()
            println("ЗАГРУЖЕННЫЙ JSON: $usersJson")
            println("Контакты пользователя: ${userData?.contacts}")
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Ошибка загрузки контактов", Toast.LENGTH_SHORT).show()
        }
    }

    fun saveContact(contact: Contact) {
        val prefs = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val currentUser = prefs.getString("current_user", null) ?: return
        val usersJson = prefs.getString("users", "{}")

        try {
            val type = object : TypeToken<MutableMap<String, UserData>>() {}.type
            val users = Gson().fromJson<MutableMap<String, UserData>>(usersJson, type) ?: mutableMapOf()
            val userData = users[currentUser]
            if (userData != null) {
                userData.contacts.add(contact)
                // 1. Сохраняем в SharedPreferences
                prefs.edit().putString("users", Gson().toJson(users)).apply()
                println("СОХРАНЕННЫЙ JSON: ${Gson().toJson(users)}")
                // 2. Добавляем в локальный список
                contactList.add(contact)
                // 3. Уведомляем адаптер
                adapter.notifyItemInserted(contactList.size - 1)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Ошибка сохранения", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onResume() {
        super.onResume()
        loadCurrentUserContacts()
    }
}