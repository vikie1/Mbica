package io.vikie1.github.mbica.util

import org.json.JSONArray
import org.json.JSONObject

fun JSONArray.toJSONObjectList(): List<JSONObject> =
    (0 until length()).mapNotNull { index -> optJSONObject(index) }