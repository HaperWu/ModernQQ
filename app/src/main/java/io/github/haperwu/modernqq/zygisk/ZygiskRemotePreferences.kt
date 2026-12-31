package io.github.haperwu.modernqq.zygisk

import android.content.SharedPreferences
import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.ByteArrayInputStream

internal object ModuleSettingsXmlParser {
    /** Parse the module app's `shared_prefs/settings.xml` into a key/value snapshot. */
    fun parse(bytes: ByteArray): Map<String, Any> {
        val parser = Xml.newPullParser()
        parser.setInput(ByteArrayInputStream(bytes), "utf-8")
        val result = LinkedHashMap<String, Any>()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == "map") {
                parseMap(parser, result)
                break
            }
            event = parser.next()
        }
        return result
    }

    private fun parseMap(parser: XmlPullParser, result: MutableMap<String, Any>) {
        var event = parser.next()
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG) {
                val name = parser.getAttributeValue(null, "name")
                when (parser.name) {
                    "string" -> {
                        val value = readText(parser)
                        if (name != null) result[name] = value
                    }
                    "set" -> {
                        val values = LinkedHashSet<String>()
                        readStringSet(parser, values)
                        if (name != null) result[name] = values
                    }
                    "int" -> {
                        val value = parser.getAttributeValue(null, "value")?.toIntOrNull()
                        if (name != null && value != null) result[name] = value
                        skipTag(parser)
                    }
                    "long" -> {
                        val value = parser.getAttributeValue(null, "value")?.toLongOrNull()
                        if (name != null && value != null) result[name] = value
                        skipTag(parser)
                    }
                    "float" -> {
                        val value = parser.getAttributeValue(null, "value")?.toFloatOrNull()
                        if (name != null && value != null) result[name] = value
                        skipTag(parser)
                    }
                    "boolean" -> {
                        val value = parser.getAttributeValue(null, "value")?.toBooleanStrictOrNull()
                        if (name != null && value != null) result[name] = value
                        skipTag(parser)
                    }
                    else -> skipTag(parser)
                }
            } else if (event == XmlPullParser.END_TAG && parser.name == "map") {
                return
            }
            event = parser.next()
        }
    }

    private fun readText(parser: XmlPullParser): String {
        if (parser.isEmptyElementTag) return ""
        val text = StringBuilder()
        var event = parser.next()
        while (event != XmlPullParser.END_TAG) {
            if (event == XmlPullParser.TEXT || event == XmlPullParser.CDSECT) text.append(parser.text)
            event = parser.next()
        }
        return text.toString()
    }

    private fun readStringSet(parser: XmlPullParser, values: MutableSet<String>) {
        if (parser.isEmptyElementTag) return
        var event = parser.next()
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == "string") {
                values += readText(parser)
            } else if (event == XmlPullParser.END_TAG && parser.name == "set") {
                return
            }
            event = parser.next()
        }
    }

    private fun skipTag(parser: XmlPullParser) {
        if (parser.isEmptyElementTag) return
        var depth = 1
        while (depth > 0) {
            when (parser.next()) {
                XmlPullParser.START_TAG -> depth++
                XmlPullParser.END_TAG -> depth--
                XmlPullParser.END_DOCUMENT -> return
            }
        }
    }
}

/** Read-only snapshot used by the Zygisk backend; writes go through HostSettingsPrefs' local copy. */
internal class ZygiskRemotePreferences(values: Map<String, Any>) : SharedPreferences {
    private val values: Map<String, Any> = HashMap(values)

    override fun getAll(): Map<String, *> = HashMap(values)

    override fun getString(key: String, defValue: String?): String? =
        values[key] as? String ?: defValue

    override fun getStringSet(key: String, defValues: Set<String>?): Set<String>? {
        @Suppress("UNCHECKED_CAST")
        return values[key] as? Set<String> ?: defValues
    }

    override fun getInt(key: String, defValue: Int): Int = values[key] as? Int ?: defValue

    override fun getLong(key: String, defValue: Long): Long = values[key] as? Long ?: defValue

    override fun getFloat(key: String, defValue: Float): Float = values[key] as? Float ?: defValue

    override fun getBoolean(key: String, defValue: Boolean): Boolean =
        values[key] as? Boolean ?: defValue

    override fun contains(key: String): Boolean = values.containsKey(key)

    override fun edit(): SharedPreferences.Editor =
        throw UnsupportedOperationException("Zygisk remote preferences are read-only")

    override fun registerOnSharedPreferenceChangeListener(
        listener: SharedPreferences.OnSharedPreferenceChangeListener,
    ) = Unit

    override fun unregisterOnSharedPreferenceChangeListener(
        listener: SharedPreferences.OnSharedPreferenceChangeListener,
    ) = Unit
}
