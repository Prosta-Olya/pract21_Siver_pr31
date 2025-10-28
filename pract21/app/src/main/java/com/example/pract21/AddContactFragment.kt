package com.example.pract21

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.example.pract21.databinding.FragmentAddContactBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import android.content.Context
import com.example.pract21.Contact

class AddContactFragment : Fragment() {

    private var _binding: FragmentAddContactBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddContactBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSave.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()

            if (name.isEmpty() || phone.isEmpty()) {
                Toast.makeText(context, "Заполните все поля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            saveContactToPrefs(name, phone)

            // Возвращаемся назад
            parentFragmentManager.popBackStack()
        }

        binding.btnCancel.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    private fun saveContactToPrefs(name: String, phone: String) {
        val prefs = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val currentUser = prefs.getString("current_user", null) ?: return
        val usersJson = prefs.getString("users", "{}")

        try {
            val type = object : TypeToken<MutableMap<String, UserData>>() {}.type
            val users = Gson().fromJson<MutableMap<String, UserData>>(usersJson, type) ?: mutableMapOf()

            val userData = users[currentUser]
            if (userData != null) {
                // Создаём новый контакт
                val newContact = Contact(name, phone)
                userData.contacts.add(newContact)

                // Сохраняем обратно
                prefs.edit().putString("users", Gson().toJson(users)).apply()

                println("Контакт сохранён! Новый JSON: ${Gson().toJson(users)}")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Ошибка сохранения контакта", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}