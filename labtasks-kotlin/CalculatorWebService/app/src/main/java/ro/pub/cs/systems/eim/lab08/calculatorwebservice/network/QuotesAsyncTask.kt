package ro.pub.cs.systems.eim.lab08.calculatorwebservice.network

import android.os.AsyncTask
import android.util.Log
import android.widget.TextView
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import ro.pub.cs.systems.eim.lab08.calculatorwebservice.general.Constants

class QuotesAsyncTask(private val quoteTextView: TextView) : AsyncTask<Void, Void, String>() {

    override fun doInBackground(vararg params: Void?): String? {
        val client = OkHttpClient()
        val request = Request.Builder()
            .url("https://dummyjson.com/quotes")
            .build()

        return try {
            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: return "Error: empty response"
            val jsonObject = JSONObject(body)
            val quotesArray = jsonObject.getJSONArray("quotes")
            val firstQuote = quotesArray.getJSONObject(0)
            val quote = firstQuote.getString("quote")
            val author = firstQuote.getString("author")
            "\"$quote\"\n- $author"
        } catch (e: Exception) {
            Log.e(Constants.TAG, "Quote request failed: ${e.message}")
            "Error: ${e.message}"
        }
    }

    override fun onPostExecute(result: String?) {
        quoteTextView.text = result
    }
}