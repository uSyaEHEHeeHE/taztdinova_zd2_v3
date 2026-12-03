package com.example.taztdinova_zd2_v1

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONObject

class ListFragment : Fragment() {

    private lateinit var dao: HealthDao
    private lateinit var adapter: RecordAdapter
    private var owner: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerView)
        val btnAddMore = view.findViewById<AppCompatButton>(R.id.btnAddMore)
        val btnBackList = view.findViewById<AppCompatButton>(R.id.btnBackList)

        val prefs = requireActivity().getSharedPreferences("health_prefs", Context.MODE_PRIVATE)
        val userJson = prefs.getString("current_user_json", null)
        if (userJson != null) {
            owner = JSONObject(userJson).optString("name", "")
        }

        dao = HealthDatabase.getDatabase(requireContext()).healthDao()
        adapter = RecordAdapter(emptyList()) { record ->
            dao.deleteRecord(record)
            loadRecords()
            Toast.makeText(requireContext(), R.string.msg_record_deleted, Toast.LENGTH_SHORT).show()
        }

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
        loadRecords()

        btnAddMore.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, AddRecordFragment())
                .addToBackStack(null)
                .commit()
        }

        btnBackList.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    private fun loadRecords() {
        adapter.updateData(dao.getRecordsByOwner(owner))
    }
}
