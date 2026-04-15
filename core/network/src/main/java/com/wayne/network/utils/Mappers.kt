package com.wayne.network.utils

import kotlin.reflect.KProperty1
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.memberProperties

@Target(AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.RUNTIME)
annotation class JsonField(val name: String)

/** Api Request 的拓展函式 */
inline fun <reified T : Any> T.toStringMap(): Map<String, String> {
    val result = linkedMapOf<String, String>() // 有序（可選）
    @Suppress("UNCHECKED_CAST")
    for (prop in T::class.memberProperties) {
        val key = prop.findAnnotation<JsonField>()?.name ?: prop.name
        val v = prop.get(this) ?: continue
        when {
            isLeaf(v) -> result[key] = v.toString()
            v is Iterable<*> -> v.forEachIndexed { i, elem ->
                if (elem != null) putFlattened(result, "$key[$i]", elem)
            }
            v is Array<*> -> v.forEachIndexed { i, elem ->
                if (elem != null) putFlattened(result, "$key[$i]", elem)
            }
            else -> {
                // 物件：展開成 key[subKey]
                @Suppress("UNCHECKED_CAST")
                for (p in v::class.memberProperties as Collection<KProperty1<Any, *>>) {
                    val subKey = p.findAnnotation<JsonField>()?.name ?: p.name
                    val subVal = p.get(v) ?: continue
                    putFlattened(result, "$key[$subKey]", subVal)
                }
            }
        }
    }
    return result
}

fun isLeaf(v: Any) = when (v) {
    is String, is Number, is Boolean, is Char, is Enum<*> -> true
    else -> false
}

fun putFlattened(
    map: MutableMap<String, String>,
    prefix: String,
    value: Any
) {
    when {
        isLeaf(value) -> {
            map[prefix] = value.toString()
        }
        value is Iterable<*> -> {
            value.forEachIndexed { i, elem ->
                if (elem != null) {
                    putFlattened(map, "$prefix[$i]", elem)
                }
            }
        }
        value is Array<*> -> {
            value.forEachIndexed { i, elem ->
                if (elem != null) {
                    putFlattened(map, "$prefix[$i]", elem)
                }
            }
        }
        else -> {
            // 當作資料物件：展開成 prefix[childKey]
            val kClass = value::class
            @Suppress("UNCHECKED_CAST")
            for (p in kClass.memberProperties as Collection<KProperty1<Any, *>>) {
                val childKey = p.findAnnotation<JsonField>()?.name ?: p.name
                val childVal = p.get(value) ?: continue
                putFlattened(map, "$prefix[$childKey]", childVal)
            }
        }
    }
}