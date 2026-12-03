package com.example.taztdinova_zd2_v1

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import com.google.gson.JsonElement
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AddRecordFragment : Fragment() {

    private val apiService by lazy { HabitApiService.create() }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_add_record, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etType = view.findViewById<EditText>(R.id.etType)
        val etValue = view.findViewById<EditText>(R.id.etValue)
        val btnSendApi = view.findViewById<AppCompatButton>(R.id.btnSendApi)
        val btnSave = view.findViewById<AppCompatButton>(R.id.btnSave)
        val btnBack = view.findViewById<AppCompatButton>(R.id.btnBack)
        val tvApiStatus = view.findViewById<TextView>(R.id.tvApiStatus)

        val prefs = requireActivity().getSharedPreferences("health_prefs", Context.MODE_PRIVATE)
        val lastApiJson = prefs.getString("last_api_json", null)
        if (lastApiJson != null) {
            tvApiStatus.text = getString(R.string.api_saved_format, lastApiJson)
        }

        btnSendApi.setOnClickListener {
            val typeLower = etType.text.toString().trim().lowercase(Locale.getDefault())
            val rawValue = etValue.text.toString().trim().replace(',', '.')
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

            val call: Call<JsonElement> = when {
                (typeLower.contains("вод") || typeLower.contains("water")) && rawValue.toIntOrNull() != null -> {
                    apiService.logWater(
                        HabitApiService.API_TOKEN,
                        WaterBody(rawValue.toInt(), today)
                    )
                }
                (typeLower.contains("шаг") || typeLower.contains("step")) && rawValue.toIntOrNull() != null -> {
                    apiService.logSteps(
                        HabitApiService.API_TOKEN,
                        StepsBody(rawValue.toInt(), today)
                    )
                }
                (typeLower.contains("вес") || typeLower.contains("weight")) && rawValue.toDoubleOrNull() != null -> {
                    apiService.logWeight(
                        HabitApiService.API_TOKEN,
                        WeightBody(rawValue.toDouble(), today)
                    )
                }
                else -> {
                    apiService.getDailyNutrition(HabitApiService.API_TOKEN, today)
                }
            }

            tvApiStatus.text = getString(R.string.api_loading)

            call.enqueue(object : Callback<JsonElement> {
                override fun onResponse(call: Call<JsonElement>, response: Response<JsonElement>) {
                    if (!isAdded) {
                        return
                    }
                    if (response.isSuccessful && response.body() != null) {
                        val jsonText = response.body().toString()
                        val shortText = if (jsonText.length > 90) {
                            jsonText.substring(0, 90) + "..."
                        } else {
                            jsonText
                        }
                        prefs.edit().putString("last_api_json", shortText).apply()
                        tvApiStatus.text = getString(R.string.api_ok_format, shortText)
                        Log.d("HabitLog", "API OK: $jsonText")
                    } else {
                        tvApiStatus.text = getString(R.string.api_code_format, response.code())
                        Toast.makeText(
                            requireContext(),
                            getString(R.string.api_code_format, response.code()),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                    if (!isAdded) {
                        return
                    }
                    Log.d("HabitLog", "API error: ${t.message}")
                    tvApiStatus.text = getString(R.string.msg_api_error)
                    Toast.makeText(requireContext(), R.string.msg_api_error, Toast.LENGTH_SHORT).show()
                }
            })
        }

        btnSave.setOnClickListener {
            val typeText = etType.text.toString().trim()
            val valueText = etValue.text.toString().trim()

            if (typeText.isEmpty() || valueText.isEmpty()) {
                Toast.makeText(requireContext(), R.string.msg_empty_record, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val userJson = prefs.getString("current_user_json", null)
            val owner = if (userJson != null) {
                JSONObject(userJson).optString("name", "")
            } else {
                ""
            }

            val record = HealthRecord(
                owner = owner,
                recordType = typeText,
                recordValue = valueText
            )
            HealthDatabase.getDatabase(requireContext()).healthDao().insertRecord(record)
            Toast.makeText(requireContext(), R.string.msg_record_saved, Toast.LENGTH_SHORT).show()
            etValue.setText("")
        }

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }
}
