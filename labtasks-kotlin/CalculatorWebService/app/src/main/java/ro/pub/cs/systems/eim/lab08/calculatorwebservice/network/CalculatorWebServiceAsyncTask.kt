package ro.pub.cs.systems.eim.lab08.calculatorwebservice.network

import android.content.Context
import android.os.AsyncTask
import android.util.Log
import android.widget.TextView
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import ro.pub.cs.systems.eim.lab08.calculatorwebservice.data.OperationsDatabaseHelper
import ro.pub.cs.systems.eim.lab08.calculatorwebservice.general.Constants

class CalculatorWebServiceAsyncTask(
    private val resultTextView: TextView,
    private val context: Context
) : AsyncTask<String, Void, String>() {

    override fun doInBackground(vararg params: String?): String? {
        val operator1 = params[0]
        val operator2 = params[1]
        val operation = params[2]
        val method = params[3]?.toInt() ?: 0

        if (operator1.isNullOrEmpty() || operator2.isNullOrEmpty()) {
            return Constants.ERROR_MESSAGE_EMPTY
        }

        val client = OkHttpClient()

        val request = if (method == Constants.GET_OPERATION) {
            val url = Constants.GET_WEB_SERVICE_ADDRESS + "?" +
                    Constants.OPERATION_ATTRIBUTE + "=" + operation + "&" +
                    Constants.OPERATOR1_ATTRIBUTE + "=" + operator1 + "&" +
                    Constants.OPERATOR2_ATTRIBUTE + "=" + operator2
            Request.Builder()
                .url(url)
                .build()
        } else {
            val postBody = FormBody.Builder()
                .add(Constants.OPERATION_ATTRIBUTE, operation.orEmpty())
                .add(Constants.OPERATOR1_ATTRIBUTE, operator1)
                .add(Constants.OPERATOR2_ATTRIBUTE, operator2)
                .build()
            Request.Builder()
                .url(Constants.POST_WEB_SERVICE_ADDRESS)
                .post(postBody)
                .build()
        }

        val result = try {
            val response = client.newCall(request).execute()
            response.body?.string() ?: "Error: empty response"
        } catch (e: Exception) {
            Log.e(Constants.TAG, "Request failed: ${e.message}")
            "Error: ${e.message}"
        }

        val methodName = if (method == Constants.GET_OPERATION) "GET" else "POST"
        OperationsDatabaseHelper(context).insertOperation(operator1, operator2, operation.orEmpty(), methodName, result)

        return result
    }

    override fun onPostExecute(result: String?) {
        resultTextView.text = result
    }
}