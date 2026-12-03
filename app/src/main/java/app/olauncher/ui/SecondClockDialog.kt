package app.olauncher.ui

import android.content.Context
import android.view.LayoutInflater
import android.view.WindowManager
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.doAfterTextChanged
import app.olauncher.R
import app.olauncher.databinding.DialogSecondClockBinding
import app.olauncher.helper.OlDialog
import app.olauncher.helper.timeZoneCity
import java.util.TimeZone

private data class CityTimeZone(val id: String, val label: String) {
    override fun toString() = label
}

internal fun createSecondClockDialog(
    context: Context,
    currentTimeZone: String?,
    onSelect: (String?) -> Unit,
): OlDialog {
    val dialog = OlDialog(context)
    val binding = DialogSecondClockBinding.inflate(LayoutInflater.from(dialog.context))
    val regions = setOf(
        "Africa", "America", "Antarctica", "Arctic", "Asia", "Atlantic",
        "Australia", "Europe", "Indian", "Pacific",
    )
    val cities = TimeZone.getAvailableIDs()
        .filter { it.substringBefore('/') in regions }
        .map { id ->
            val region = id.substringBeforeLast('/').replace('/', ' ').replace('_', ' ')
            CityTimeZone(id, context.getString(R.string.second_clock_city_region, timeZoneCity(id), region))
        }
        .sortedBy { it.label }
    val adapter = ArrayAdapter<CityTimeZone>(
        dialog.context, android.R.layout.simple_list_item_1, cities.toMutableList()
    )
    binding.cities.adapter = adapter
    binding.cities.emptyView = binding.noCities
    binding.cities.setOnItemClickListener { _, _, position, _ ->
        val city = adapter.getItem(position) ?: return@setOnItemClickListener
        onSelect(city.id)
        dialog.dismiss()
    }
    binding.citySearch.doAfterTextChanged { text ->
        val query = text.toString().trim()
        adapter.setNotifyOnChange(false)
        adapter.clear()
        adapter.addAll(cities.filter { it.label.contains(query, ignoreCase = true) })
        adapter.notifyDataSetChanged()
        binding.cities.setSelection(0)
    }

    dialog.setTitle(context.getText(R.string.second_clock_title))
    dialog.setView(binding.root)
    dialog.setButton(AlertDialog.BUTTON_NEGATIVE, context.getText(R.string.close)) { _, _ -> }
    if (currentTimeZone != null) {
        dialog.setButton(AlertDialog.BUTTON_NEUTRAL, context.getText(R.string.second_clock_turn_off)) { _, _ ->
            onSelect(null)
        }
    }
    dialog.window?.setSoftInputMode(
        WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN
    )
    return dialog
}
