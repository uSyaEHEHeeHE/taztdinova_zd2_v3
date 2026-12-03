package com.example.taztdinova_zd2_v1

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import org.json.JSONObject

class LoginFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = requireActivity().getSharedPreferences("health_prefs", Context.MODE_PRIVATE)
        val etName = view.findViewById<EditText>(R.id.etName)
        val etPassword = view.findViewById<EditText>(R.id.etPassword)
        val btnLogin = view.findViewById<AppCompatButton>(R.id.btnLogin)

        btnLogin.setOnClickListener {
            val name = etName.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (name.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), R.string.msg_empty_auth, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val savedUserJson = prefs.getString("user_$name", null)
            if (savedUserJson != null) {
                val savedObj = JSONObject(savedUserJson)
                if (savedObj.optString("password") != password) {
                    Toast.makeText(requireContext(), R.string.msg_wrong_password, Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            } else {
                val userJson = JSONObject()
                    .put("name", name)
                    .put("password", password)
                    .toString()
                prefs.edit().putString("user_$name", userJson).apply()
            }

            val activeJson = JSONObject().put("name", name).toString()
            prefs.edit().putString("current_user_json", activeJson).apply()

            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, MenuFragment())
                .addToBackStack(null)
                .commit()
        }
    }
}
