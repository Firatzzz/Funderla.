package com.funderla.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.funderla.data.models.AppNotification
import com.funderla.data.models.BarChartPoint
import com.funderla.data.models.Bill
import com.funderla.data.models.Goal
import com.funderla.data.models.GoalColor
import com.funderla.data.models.MoneyRequest
import com.funderla.data.models.PersistedAppData
import com.funderla.data.models.Transaction
import com.funderla.data.models.TransactionCategory
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

private val Context.appDataStore: DataStore<Preferences> by preferencesDataStore(name = "funderla_app_data")

interface AppDataRepository {
    suspend fun loadAppData(): PersistedAppData?
    suspend fun saveAppData(data: PersistedAppData)
    suspend fun clearAppData()
}

class AppDataStore(private val context: Context) : AppDataRepository {

    private object Keys {
        val APP_DATA_JSON = stringPreferencesKey("app_data_json")
    }

    override suspend fun loadAppData(): PersistedAppData? {
        val raw = context.appDataStore.data.first()[Keys.APP_DATA_JSON] ?: return null
        return runCatching { decodeFromJson(raw) }.getOrNull()
    }

    override suspend fun saveAppData(data: PersistedAppData) {
        val json = encodeToJson(data)
        context.appDataStore.edit { prefs ->
            prefs[Keys.APP_DATA_JSON] = json
        }
    }

    override suspend fun clearAppData() {
        context.appDataStore.edit { prefs ->
            prefs.remove(Keys.APP_DATA_JSON)
        }
    }

    companion object {
        fun encodeToJson(data: PersistedAppData): String {
            val root = JSONObject()
            root.put("balance", data.balance)
            root.put("balanceHidden", data.balanceHidden)
            root.put("monthlySpending", data.monthlySpending)
            root.put("profileCompletion", data.profileCompletion)
            root.put("primaryPaymentEnabled", data.primaryPaymentEnabled)
            root.put("selectedMonth", data.selectedMonth)

            root.put("selectedInterests", JSONArray(data.selectedInterests.toList()))

            root.put("transactions", JSONArray().apply {
                data.transactions.forEach { tx ->
                    put(JSONObject().apply {
                        put("id", tx.id)
                        put("title", tx.title)
                        put("category", tx.category.name)
                        put("dateLabel", tx.dateLabel)
                        put("amount", tx.amount)
                        put("isExpense", tx.isExpense)
                        put("month", tx.month)
                        put("timestamp", tx.timestamp)
                    })
                }
            })

            root.put("bills", JSONArray().apply {
                data.bills.forEach { b ->
                    put(JSONObject().apply {
                        put("id", b.id)
                        put("title", b.title)
                        put("dueDate", b.dueDate)
                        put("amount", b.amount)
                        put("isPaid", b.isPaid)
                        put("serviceName", b.serviceName)
                    })
                }
            })

            fun encodeGoals(goals: List<Goal>): JSONArray = JSONArray().apply {
                goals.forEach { g ->
                    put(JSONObject().apply {
                        put("id", g.id)
                        put("title", g.title)
                        put("savedAmount", g.savedAmount)
                        put("targetAmount", g.targetAmount)
                        put("color", g.color.name)
                        put("isShared", g.isShared)
                    })
                }
            }

            root.put("goals", encodeGoals(data.goals))
            root.put("sharedGoals", encodeGoals(data.sharedGoals))

            root.put("monthlySpendingByMonth", JSONObject().apply {
                data.monthlySpendingByMonth.forEach { (month, amount) ->
                    put(month, amount)
                }
            })

            root.put("chartBarsByMonth", JSONObject().apply {
                data.chartBarsByMonth.forEach { (month, bars) ->
                    put(month, JSONArray().apply {
                        bars.forEach { pt ->
                            put(JSONObject().apply {
                                put("label", pt.label)
                                put("amount", pt.amount)
                                put("category", pt.category.name)
                                put("dateLabel", pt.dateLabel)
                                put("weekdayLabel", pt.weekdayLabel)
                            })
                        }
                    })
                }
            })

            root.put("moneyRequests", JSONArray().apply {
                data.moneyRequests.forEach { r ->
                    put(JSONObject().apply {
                        put("id", r.id)
                        put("fromName", r.fromName)
                        put("amount", r.amount)
                        put("note", r.note)
                        put("dateLabel", r.dateLabel)
                    })
                }
            })

            root.put("notifications", JSONArray().apply {
                data.notifications.forEach { n ->
                    put(JSONObject().apply {
                        put("id", n.id)
                        put("title", n.title)
                        put("message", n.message)
                        put("timeLabel", n.timeLabel)
                        put("isUnread", n.isUnread)
                    })
                }
            })

            return root.toString()
        }

        fun decodeFromJson(raw: String): PersistedAppData {
            val root = JSONObject(raw)

            val interests = buildSet {
                val arr = root.optJSONArray("selectedInterests") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    add(arr.getString(i))
                }
            }

            val transactions = buildList {
                val arr = root.optJSONArray("transactions") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val cat = runCatching {
                        TransactionCategory.valueOf(obj.getString("category"))
                    }.getOrDefault(TransactionCategory.BELANJA)
                    add(
                        Transaction(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            category = cat,
                            dateLabel = obj.getString("dateLabel"),
                            amount = obj.getLong("amount"),
                            isExpense = obj.optBoolean("isExpense", true),
                            month = obj.optString("month", "Desember"),
                            timestamp = obj.optLong("timestamp", 0L)
                        )
                    )
                }
            }

            val bills = buildList {
                val arr = root.optJSONArray("bills") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        Bill(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            dueDate = obj.getString("dueDate"),
                            amount = obj.getLong("amount"),
                            isPaid = obj.optBoolean("isPaid", false),
                            serviceName = obj.optString("serviceName", "Tagihan")
                        )
                    )
                }
            }

            fun decodeGoals(key: String): List<Goal> = buildList {
                val arr = root.optJSONArray(key) ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val color = runCatching {
                        GoalColor.valueOf(obj.getString("color"))
                    }.getOrDefault(GoalColor.PINK)
                    add(
                        Goal(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            savedAmount = obj.getLong("savedAmount"),
                            targetAmount = obj.getLong("targetAmount"),
                            color = color,
                            isShared = obj.optBoolean("isShared", false)
                        )
                    )
                }
            }

            val spendingByMonth = buildMap {
                val obj = root.optJSONObject("monthlySpendingByMonth") ?: JSONObject()
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    put(k, obj.getLong(k))
                }
            }

            val chartBars = buildMap {
                val obj = root.optJSONObject("chartBarsByMonth") ?: JSONObject()
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val month = keys.next()
                    val arr = obj.getJSONArray(month)
                    val list = buildList {
                        for (i in 0 until arr.length()) {
                            val pt = arr.getJSONObject(i)
                            val cat = runCatching {
                                TransactionCategory.valueOf(pt.getString("category"))
                            }.getOrDefault(TransactionCategory.BELANJA)
                            add(
                                BarChartPoint(
                                    label = pt.getString("label"),
                                    amount = pt.getLong("amount"),
                                    category = cat,
                                    dateLabel = pt.optString("dateLabel", pt.getString("label")),
                                    weekdayLabel = pt.optString("weekdayLabel", "")
                                )
                            )
                        }
                    }
                    put(month, list)
                }
            }

            val moneyRequests = buildList {
                val arr = root.optJSONArray("moneyRequests") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        MoneyRequest(
                            id = obj.getString("id"),
                            fromName = obj.getString("fromName"),
                            amount = obj.getLong("amount"),
                            note = obj.getString("note"),
                            dateLabel = obj.getString("dateLabel")
                        )
                    )
                }
            }

            val notifications = buildList {
                val arr = root.optJSONArray("notifications") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        AppNotification(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            message = obj.getString("message"),
                            timeLabel = obj.getString("timeLabel"),
                            isUnread = obj.optBoolean("isUnread", false)
                        )
                    )
                }
            }

            return PersistedAppData(
                balance = root.optLong("balance", 0L),
                balanceHidden = root.optBoolean("balanceHidden", false),
                monthlySpending = root.optLong("monthlySpending", 0L),
                transactions = transactions,
                bills = bills,
                goals = decodeGoals("goals"),
                sharedGoals = decodeGoals("sharedGoals"),
                profileCompletion = root.optInt("profileCompletion", 80),
                selectedInterests = interests,
                primaryPaymentEnabled = root.optBoolean("primaryPaymentEnabled", true),
                selectedMonth = root.optString("selectedMonth", "Desember"),
                chartBarsByMonth = chartBars,
                monthlySpendingByMonth = spendingByMonth,
                moneyRequests = moneyRequests,
                notifications = notifications
            )
        }
    }
}
