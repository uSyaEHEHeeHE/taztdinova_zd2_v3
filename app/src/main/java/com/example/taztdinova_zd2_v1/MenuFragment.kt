package com.example.taztdinova_zd2_v1

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import org.json.JSONObject

class MenuFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_menu, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvUserName = view.findViewById<TextView>(R.id.tvUserName)
        val btnAddRecord = view.findViewById<LinearLayout>(R.id.btnAddRecord)
        val btnViewList = view.findViewById<LinearLayout>(R.id.btnViewList)
        val btnLogout = view.findViewById<LinearLayout>(R.id.btnLogout)

        val prefs = requireActivity().getSharedPreferences("health_prefs", Context.MODE_PRIVATE)
        val userJson = prefs.getString("current_user_json", null)
        if (userJson != null) {
            val name = JSONObject(userJson).optString("name", "")
            if (name.isNotEmpty()) {
                tvUserName.text = getString(R.string.menu_user_format, name)
            }
        }

        btnAddRecord.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, AddRecordFragment())
                .addToBackStack(null)
                .commit()
        }

        btnViewList.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, ListFragment())
                .addToBackStack(null)
                .commit()
        }

        btnLogout.setOnClickListener {
            parentFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        }
    }
}
