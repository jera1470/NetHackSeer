package com.example.nethackseer.data.local

import android.content.Context
import com.example.nethackseer.data.model.ObjectFormula
import com.example.nethackseer.data.model.ObjectReferenceData
import com.example.nethackseer.data.model.ObjectTable
import org.json.JSONArray
import org.json.JSONObject

object ObjectReferenceLoader {

    private const val ASSET_PATH = "nethack_data/nethack500/object_tables500.json"

    @Volatile
    private var cache: Map<String, ObjectReferenceData>? = null

    fun getForItem(context: Context, itemName: String): ObjectReferenceData? {
        return getAll(context)[itemName]
    }

    fun getAll(context: Context): Map<String, ObjectReferenceData> {
        cache?.let { return it }
        return synchronized(this) {
            cache ?: loadFromAssets(context.applicationContext).also { cache = it }
        }
    }

    private fun loadFromAssets(context: Context): Map<String, ObjectReferenceData> {
        val raw = context.assets.open(ASSET_PATH).bufferedReader().use { it.readText() }
        val root = JSONObject(raw)

        // parse reusable templates that multiple items can reference by id
        val templates = mutableMapOf<String, ObjectReferenceData>()
        root.optJSONObject("templates")?.let { templatesJson ->
            val keys = templatesJson.keys()
            while (keys.hasNext()) {
                val id = keys.next()
                templates[id] = parseEntry(templatesJson.getJSONObject(id), emptyMap())
            }
        }

        val items = mutableMapOf<String, ObjectReferenceData>()
        root.optJSONObject("items")?.let { itemsJson ->
            val keys = itemsJson.keys()
            while (keys.hasNext()) {
                val name = keys.next()
                items[name] = parseEntry(itemsJson.getJSONObject(name), templates)
            }
        }
        return items
    }

    private fun parseEntry(
        obj: JSONObject,
        templates: Map<String, ObjectReferenceData>
    ): ObjectReferenceData {
        val tables = mutableListOf<ObjectTable>()
        val formulas = mutableListOf<ObjectFormula>()

        // append shared template content before item-specific entries
        obj.optJSONArray("templateRefs")?.let { refs ->
            for (i in 0 until refs.length()) {
                val ref = templates[refs.getString(i)] ?: continue
                tables.addAll(ref.tables)
                formulas.addAll(ref.formulas)
            }
        }

        obj.optJSONArray("tables")?.let { arr ->
            for (i in 0 until arr.length()) {
                tables.add(parseTable(arr.getJSONObject(i)))
            }
        }

        obj.optJSONArray("formulas")?.let { arr ->
            for (i in 0 until arr.length()) {
                formulas.add(parseFormula(arr.getJSONObject(i)))
            }
        }

        return ObjectReferenceData(tables = tables, formulas = formulas)
    }

    private fun parseTable(obj: JSONObject): ObjectTable {
        return ObjectTable(
            title = obj.getString("title"),
            headers = obj.getJSONArray("headers").toStringList(),
            rows = obj.getJSONArray("rows").let { rowsArr ->
                List(rowsArr.length()) { i -> rowsArr.getJSONArray(i).toStringList() }
            },
            note = obj.optNullableString("note"),
            matchEffect = obj.optNullableString("matchEffect")
        )
    }

    private fun parseFormula(obj: JSONObject): ObjectFormula {
        return ObjectFormula(
            label = obj.getString("label"),
            expression = obj.getString("expression"),
            note = obj.optNullableString("note"),
            matchEffect = obj.optNullableString("matchEffect")
        )
    }

    private fun JSONArray.toStringList(): List<String> {
        return List(length()) { i -> getString(i) }
    }

    private fun JSONObject.optNullableString(key: String): String? {
        return if (isNull(key)) null else optString(key).takeIf { it.isNotEmpty() }
    }
}
