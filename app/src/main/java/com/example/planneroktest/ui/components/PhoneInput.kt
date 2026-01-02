package com.example.planneroktest.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

data class CountryData(
    val code: String,
    val name: String,
    val mask: String,
    val flagEmoji: String
)

val countries = listOf(
    CountryData("7", "Russia", "+7 (###) ###-##-##", "🇷🇺"),
    CountryData("1", "USA", "+1 (###) ###-####", "🇺🇸"),
    CountryData("44", "United Kingdom", "+44 #### ######", "🇬🇧"),
    CountryData("49", "Germany", "+49 #### ########", "🇩🇪"),
    CountryData("31", "Netherlands", "+31 ## ### ####", "🇳🇱"),
    CountryData("375", "Belarus", "+375 (##) ###-##-##", "🇧🇾"),
    CountryData("", "Unknown", "+# (###) ###-##-##", "🌍")
)

private fun detectCountry(digits: String): CountryData {
    val match = countries
        .asSequence()
        .filter { it.code.isNotEmpty() && digits.startsWith(it.code) }
        .maxByOrNull { it.code.length }
    return match ?: countries.last()
}

@Composable
fun PhoneInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val digitsOnly = remember(value) { value.filter { it.isDigit() } }
    val country = remember(digitsOnly) { detectCountry(digitsOnly) }
    var menuExpanded by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            val digits = input.filter { it.isDigit() }
            val russianDigitsLength = 15

            if (digits.length <= russianDigitsLength) {
                val normalized = if (digits.startsWith("8")) "7" + digits.drop(1) else digits
                onValueChange(normalized)
            }
        },
        label = { Text("Телефон") },
        placeholder = { Text(country.mask) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        visualTransformation = MaskVisualTransformation(country.mask),
        leadingIcon = {
            Box {
                Row(
                    modifier = Modifier
                        .clickable {
                            menuExpanded = true
                        }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = country.flagEmoji,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Выбор страны",
                        modifier = Modifier.padding(start = 2.dp)
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    countries
                        .filter { it.code.isNotEmpty() }
                        .forEach { c ->
                            DropdownMenuItem(
                                text = { Text("${c.flagEmoji}  +${c.code}  ${c.name}") },
                                onClick = {
                                    menuExpanded = false
                                    val current = detectCountry(digitsOnly)
                                    val rest =
                                        if (current.code.isNotEmpty() && digitsOnly.startsWith(
                                                current.code
                                            )
                                        ) {
                                            digitsOnly.drop(current.code.length)
                                        } else {
                                            digitsOnly
                                        }
                                    val newValue = (c.code + rest).take(15)
                                    onValueChange(newValue)
                                }
                            )
                        }
                }
            }
        },
        modifier = modifier
    )
}

class MaskVisualTransformation(private val mask: String) : VisualTransformation {

    private fun isSlot(c: Char): Boolean = c == '#' || c.isDigit()

    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        if (raw.isEmpty()) {
            return TransformedText(AnnotatedString(""), OffsetMapping.Identity)
        }

        val hasSlotAfter = BooleanArray(mask.length + 1)
        var seen = false
        for (i in mask.length - 1 downTo 0) {
            if (isSlot(mask[i])) seen = true
            hasSlotAfter[i] = seen
        }

        val out = StringBuilder()
        val originalToTransformed = IntArray(raw.length + 1)
        originalToTransformed[0] = 0

        val transformedToOriginal = ArrayList<Int>(raw.length + mask.length + 1)
        transformedToOriginal.add(0)

        var rawIndex = 0

        for (i in mask.indices) {
            if (rawIndex >= raw.length) break

            val c = mask[i]
            if (isSlot(c)) {
                out.append(raw[rawIndex])
                rawIndex++
                originalToTransformed[rawIndex] = out.length
                transformedToOriginal.add(rawIndex)
            } else {
                if (hasSlotAfter[i]) {
                    out.append(c)
                    transformedToOriginal.add(rawIndex)
                }
            }
        }

        while (rawIndex < raw.length) {
            out.append(raw[rawIndex])
            rawIndex++
            originalToTransformed[rawIndex] = out.length
            transformedToOriginal.add(rawIndex)
        }

        val transformed = out.toString()

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val o = offset.coerceIn(0, originalToTransformed.lastIndex)
                return originalToTransformed[o].coerceIn(0, transformed.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val t = offset.coerceIn(0, transformedToOriginal.size - 1)
                return transformedToOriginal[t].coerceIn(0, raw.length)
            }
        }

        return TransformedText(AnnotatedString(transformed), offsetMapping)
    }
}