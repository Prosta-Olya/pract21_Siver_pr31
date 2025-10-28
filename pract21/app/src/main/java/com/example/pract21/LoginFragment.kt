package com.example.pract21

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.example.pract21.MainActivity
import com.example.pract21.R
import com.example.pract21.databinding.FragmentLoginBinding
import com.example.pract21.Contact
import com.example.pract21.UserData
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Кнопка "Войти"
        binding.btnLogin.setOnClickListener {
            login()
        }

        // Кнопка "Зарегистрироваться"
        binding.btnRegister.setOnClickListener {
            register()
        }
    }

    private fun register() {
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(context, "Заполните все поля", Toast.LENGTH_SHORT).show()
            return
        }

        val prefs = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val usersJson = prefs.getString("users", "{}")
        val users = parseUsers(usersJson)

        if (users.containsKey(username)) {
            Toast.makeText(context, "Пользователь уже существует", Toast.LENGTH_SHORT).show()
            return
        }

        users[username] = UserData(password, mutableListOf())
        prefs.edit().putString("users", Gson().toJson(users)).apply()
        prefs.edit().putString("current_user", username).apply()

        Toast.makeText(context, "Регистрация успешна!", Toast.LENGTH_SHORT).show()
        navigateToContacts()
    }

    private fun login() {
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(context, "Заполните все поля", Toast.LENGTH_SHORT).show()
            return
        }


        val prefs = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val usersJson = prefs.getString("users", "{}")
        val users = parseUsers(usersJson)


        val userData = users[username]
        if (userData == null) {
            Toast.makeText(context, "Пользователь не найден", Toast.LENGTH_SHORT).show()
            return
        }

        if (userData.password != password) {
            Toast.makeText(context, "Неверный пароль", Toast.LENGTH_SHORT).show()
            return
        }

        prefs.edit().putString("current_user", username).apply()
        navigateToContacts()
    }

    private fun parseUsers(json: String?): MutableMap<String, UserData> {
        return try {
            val type = object : TypeToken<MutableMap<String, UserData>>() {}.type
            Gson().fromJson(json, type) ?: mutableMapOf()
        } catch (e: Exception) {
            e.printStackTrace()
            mutableMapOf()
        }
    }

    private fun navigateToContacts() {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, ContactListFragment())
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}