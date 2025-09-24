package com.codepath.nationalparks

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.codepath.asynchttpclient.AsyncHttpClient
import com.codepath.asynchttpclient.RequestParams
import com.codepath.asynchttpclient.callback.JsonHttpResponseHandler
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.Headers
import org.json.JSONArray

class NationalParksFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView

    companion object {
        private const val API_KEY = "2BJhB2rWPOVAV69Ghzjz7JHAlNRGPYRy9XznroRa"
        private const val TAG = "NationalParksFragment"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_national_parks_list, container, false)

        recyclerView = view.findViewById(R.id.list)
        recyclerView.layoutManager = LinearLayoutManager(context)

        updateAdapter()

        return view
    }

    private fun updateAdapter() {
        val client = AsyncHttpClient()
        val params = RequestParams()
        params["api_key"] = API_KEY

        client["https://developer.nps.gov/api/v1/parks", params,
            object : JsonHttpResponseHandler() {
                override fun onSuccess(
                    statusCode: Int,
                    headers: Headers,
                    json: JSON
                ) {
                    val dataJSON = json.jsonObject.get("data") as JSONArray
                    val parksRawJSON = dataJSON.toString()

                    val gson = Gson()
                    val arrayParkType = object : TypeToken<List<NationalPark>>() {}.type
                    val models: List<NationalPark> = gson.fromJson(parksRawJSON, arrayParkType)

                    recyclerView.adapter =
                        NationalParksRecyclerViewAdapter(models, this@NationalParksFragment)

                    Log.d(TAG, "response successful")
                }

                override fun onFailure(
                    statusCode: Int,
                    headers: Headers,
                    response: String?,
                    throwable: Throwable?
                ) {
                    Log.e(TAG, "API call failed: $response")
                }
            }]
    }
}
