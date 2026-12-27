package `in`.krishibondhu.app

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp

data class LocationVillageRecord(
    val villageCode: String,
    val villageNameEnglish: String,
    val villageNameLocal: String,
    val subdistrictCode: String,
    val subdistrictNameEnglish: String,
    val subdistrictNameLocal: String,
    val districtCode: String,
    val districtNameEnglish: String,
    val districtNameLocal: String,
    val stateCode: String,
    val stateNameEnglish: String,
    val stateNameLocal: String
)

data class PostOfficeRecord(
    val officeName: String,
    val district: String,
    val officeType: String,
    val delivery: String
)

data class BlockRecord(
    val district: String,
    val block: String
)
object LocationData {

    fun loadWestBengalBlocks(context: Context): List<BlockRecord> {
        val csv = context.assets.open("location/west_bengal_blocks.csv")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText().removePrefix("\uFEFF") }

        val rows = parseCsv(csv)
        if (rows.isEmpty()) return emptyList()

        val header = rows.first().map { it.trim().lowercase() }
        val districtIndex = header.indexOf("district")
        val blockIndex = header.indexOf("block")

        if (districtIndex < 0 || blockIndex < 0) return emptyList()

        return rows.drop(1).mapNotNull { row ->
            val district = row.getOrNull(districtIndex)?.trim().orEmpty()
            val block = row.getOrNull(blockIndex)?.trim().orEmpty()

            if (district.isBlank() || block.isBlank()) null
            else BlockRecord(district, block)
        }.distinctBy { "${it.district}|${it.block}" }
            .sortedBy { it.block.lowercase() }
    }
    fun loadWestBengalPostOffices(context: Context): List<PostOfficeRecord> {
        val csv = context.assets.open("location/west_bengal_post_offices.csv")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText().removePrefix("\uFEFF") }

        val rows = parseCsv(csv)
        if (rows.isEmpty()) return emptyList()

        val header = rows.first().map { it.trim() }
        val index = header.withIndex().associate { it.value to it.index }

        fun value(row: List<String>, column: String): String {
            val position = index[column] ?: return ""
            return row.getOrNull(position)?.trim().orEmpty()
        }

        return rows.drop(1).mapNotNull { row ->
            val name = value(row, "officename")
            val district = value(row, "district")

            if (name.isBlank() || district.isBlank()) null
            else PostOfficeRecord(
                officeName = name,
                district = district,
                officeType = value(row, "officetype"),
                delivery = value(row, "delivery")
            )
        }.distinctBy { "${it.officeName}|${it.district}" }
            .sortedBy { it.officeName.lowercase() }
    }
    fun loadWestBengal(context: Context): List<LocationVillageRecord> {
        val csv = context.assets.open("location/west_bengal_villages.csv")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText().removePrefix("\uFEFF") }

        val rows = parseCsv(csv)
        if (rows.isEmpty()) return emptyList()

        val header = rows.first().map { it.trim() }
        val index = header.withIndex().associate { it.value to it.index }

        fun value(row: List<String>, column: String): String {
            val position = index[column] ?: return ""
            return row.getOrNull(position)?.trim().orEmpty()
        }

        return rows.drop(1)
            .mapNotNull { row ->
                val code = value(row, "villageCode")
                val village = value(row, "villageNameEnglish")
                val district = value(row, "districtNameEnglish")
                val subdistrict = value(row, "subdistrictNameEnglish")

                if (code.isBlank() || village.isBlank() ||
                    district.isBlank() || subdistrict.isBlank()
                ) {
                    null
                } else {
                    LocationVillageRecord(
                        villageCode = code,
                        villageNameEnglish = village,
                        villageNameLocal = value(row, "villageNameLocal"),
                        subdistrictCode = value(row, "subdistrictCode"),
                        subdistrictNameEnglish = subdistrict,
                        subdistrictNameLocal = value(row, "subdistrictNameLocal"),
                        districtCode = value(row, "districtCode"),
                        districtNameEnglish = district,
                        districtNameLocal = value(row, "districtNameLocal"),
                        stateCode = value(row, "stateCode"),
                        stateNameEnglish = value(row, "stateNameEnglish"),
                        stateNameLocal = value(row, "stateNameLocal")
                    )
                }
            }
            .distinctBy { it.villageCode }
            .sortedWith(
                compareBy<LocationVillageRecord> { it.districtNameEnglish.lowercase() }
                    .thenBy { it.subdistrictNameEnglish.lowercase() }
                    .thenBy { it.villageNameEnglish.lowercase() }
            )
    }

    private fun parseCsv(csv: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val row = mutableListOf<String>()
        val field = StringBuilder()
        var quoted = false
        var i = 0

        while (i < csv.length) {
            val ch = csv[i]

            when {
                ch == '"' && quoted && i + 1 < csv.length && csv[i + 1] == '"' -> {
                    field.append('"')
                    i++
                }
                ch == '"' -> quoted = !quoted
                ch == ',' && !quoted -> {
                    row.add(field.toString())
                    field.clear()
                }
                (ch == '\n' || ch == '\r') && !quoted -> {
                    row.add(field.toString())
                    field.clear()

                    if (row.any { it.isNotBlank() }) {
                        rows.add(row.toList())
                    }

                    row.clear()

                    if (ch == '\r' && i + 1 < csv.length && csv[i + 1] == '\n') {
                        i++
                    }
                }
                else -> field.append(ch)
            }

            i++
        }

        if (field.isNotEmpty() || row.isNotEmpty()) {
            row.add(field.toString())
            if (row.any { it.isNotBlank() }) {
                rows.add(row.toList())
            }
        }

        return rows
    }
}

@Composable
fun LocationDropdown(
    label: String,
    value: String,
    options: List<String>,
    enabled: Boolean,
    languageCode: String,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }

    OutlinedButton(
        onClick = {
            search = ""
            expanded = true
        },
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = buildAnnotatedString {
                append(value.ifBlank { label })
                withStyle(SpanStyle(color = Color.Red)) { append(" *") }
            },
            modifier = Modifier.weight(1f)
        )
        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
    }

    if (expanded) {
        val filtered = options.filter {
            it.contains(search.trim(), ignoreCase = true)
        }

        AlertDialog(
            onDismissRequest = { expanded = false },
            title = { Text(buildAnnotatedString {
                append(label)
                withStyle(SpanStyle(color = Color.Red)) { append(" *") }
            }) },
            text = {
                Column {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text(uiText(languageCode, "search_action")) },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null)
                        }
                    )

                    Spacer(Modifier.height(8.dp))

                    if (filtered.isEmpty()) {
                        Text(uiText(languageCode, "no_location_results"))
                    } else {
                        LazyColumn(
                            modifier = Modifier.heightIn(max = 350.dp)
                        ) {
                            items(filtered) { item ->
                                TextButton(
                                    onClick = {
                                        onSelected(item)
                                        expanded = false
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        item,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { expanded = false }) {
                    Text(uiText(languageCode, "close"))
                }
            }
        )
    }
}




