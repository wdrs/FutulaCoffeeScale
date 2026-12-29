package com.tomatishe.futulacoffeescale.ui.historyExtra

import android.R
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import androidx.appcompat.widget.AppCompatAutoCompleteTextView
import androidx.appcompat.widget.AppCompatEditText
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.tomatishe.futulacoffeescale.Dependencies
import com.tomatishe.futulacoffeescale.WeightRecordExtra
import com.tomatishe.futulacoffeescale.databinding.FragmentHistoryExtraBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class HistoryExtraFragment : Fragment() {

    private var _binding: FragmentHistoryExtraBinding? = null
    private val binding get() = _binding!!

    private var currentExtraId: Long = -1
    private var historyRecordId: Long? = -1

    private lateinit var coffeeBeanDataAuto: AppCompatAutoCompleteTextView
    private lateinit var coffeeRoastDataAuto: AppCompatAutoCompleteTextView
    private lateinit var coffeeGrinderDataAuto: AppCompatAutoCompleteTextView
    private lateinit var coffeeGrinderLevelAuto: AppCompatAutoCompleteTextView
    private lateinit var gadgetNameAuto: AppCompatAutoCompleteTextView
    private lateinit var waterTempAuto: AppCompatAutoCompleteTextView
    private lateinit var extraInfoAuto: AppCompatEditText

    private lateinit var saveButton: Button
    private lateinit var clearButton: Button
    private var currentRating: Int? = null

    companion object {
        fun newInstance(historyRecordId: Long): Fragment {
            val fragment = HistoryExtraFragment()
            fragment.arguments = Bundle().apply {
                putLong("historyRecordId", historyRecordId)
            }
            return fragment
        }
    }

    private val viewModel: HistoryExtraViewModel by viewModels()

    private suspend fun deleteCurrentExtraData() {
        coffeeBeanDataAuto.text = null
        coffeeRoastDataAuto.text = null
        coffeeGrinderDataAuto.text = null
        coffeeGrinderLevelAuto.text = null
        gadgetNameAuto.text = null
        waterTempAuto.text = null
        extraInfoAuto.text = null
        showRating(null)
        if (currentExtraId >= 0) {
            withContext(Dispatchers.IO + NonCancellable) {
                Dependencies.weightRecordRepositoryExtra.deleteWeightRecordExtraDataById(
                    currentExtraId
                )
            }
            currentExtraId = -1
            if (_binding == null) return
            showMessage(com.tomatishe.futulacoffeescale.R.string.action_deleted_extra)
            saveButton.text = getString(com.tomatishe.futulacoffeescale.R.string.extra_save_button)
        }
    }

    private suspend fun saveCurrentExtraData() {
        val weightId = historyRecordId ?: return
        val currentExtraData = WeightRecordExtra(
            weightId,
            coffeeBeanDataAuto.text.toString(),
            coffeeGrinderDataAuto.text.toString(),
            coffeeGrinderLevelAuto.text.toString(),
            gadgetNameAuto.text.toString(),
            waterTempAuto.text.toString(),
            extraInfoAuto.text.toString(),
            coffeeRoastDataAuto.text.toString(),
            currentRating
        ).toWeightRecordDbEntityExtra()
        val repository = Dependencies.weightRecordRepositoryExtra
        if (currentExtraId >= 0) {
            withContext(Dispatchers.IO + NonCancellable) {
                repository.updateWeightRecordExtraDataById(currentExtraId, currentExtraData)
            }
            if (_binding == null) return
            showMessage(com.tomatishe.futulacoffeescale.R.string.action_updated_extra)
        } else {
            currentExtraId = withContext(Dispatchers.IO + NonCancellable) {
                repository.insertWeightRecordExtraData(currentExtraData)
                repository.getOneWeightRecordExtraDataByWeightId(weightId)?.id ?: -1
            }
            if (_binding == null) return
            showMessage(com.tomatishe.futulacoffeescale.R.string.action_saved_extra)
            saveButton.text = getString(com.tomatishe.futulacoffeescale.R.string.extra_save_button_alt)
        }
    }

    private fun showMessage(messageId: Int) {
        Snackbar.make(binding.root, messageId, Snackbar.LENGTH_SHORT)
            .setAnchorView(binding.divider4).show()
    }

    private fun showRating(rating: Int?) {
        currentRating = rating
        binding.ratingSlider.value = (rating ?: 0).toFloat()
        binding.ratingLabel.text = if (rating == null) {
            getString(com.tomatishe.futulacoffeescale.R.string.rating_none)
        } else {
            getString(com.tomatishe.futulacoffeescale.R.string.rating_value, rating)
        }
    }

    // Buttons stay disabled while an action runs, so a double tap can't insert two rows
    private fun runExtraAction(action: suspend () -> Unit) {
        saveButton.isEnabled = false
        clearButton.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                action()
            } finally {
                saveButton.isEnabled = true
                clearButton.isEnabled = true
            }
        }
    }

    private fun setSuggestions(view: AppCompatAutoCompleteTextView, items: List<String?>) {
        view.setAdapter(
            ArrayAdapter(view.context, R.layout.simple_list_item_1, items.toMutableList())
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // TODO: Use the ViewModel
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryExtraBinding.inflate(inflater, container, false)
        val root: View = binding.root

        historyRecordId = this.arguments?.getLong("historyRecordId")

        coffeeBeanDataAuto = binding.coffeeBeanDataAuto
        coffeeRoastDataAuto = binding.coffeeRoastDataAuto
        coffeeGrinderDataAuto = binding.coffeeGrinderDataAuto
        coffeeGrinderLevelAuto = binding.coffeeGrinderLevelAuto
        gadgetNameAuto = binding.gadgetNameAuto
        waterTempAuto = binding.waterTempAuto
        extraInfoAuto = binding.extraInfoAuto

        saveButton = binding.saveButton
        clearButton = binding.clearButton

        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val weightId = historyRecordId ?: return

        viewLifecycleOwner.lifecycleScope.launch {
            val repository = Dependencies.weightRecordRepositoryExtra
            val brewDataExtra = repository.getOneWeightRecordExtraDataByWeightId(weightId)

            setSuggestions(coffeeBeanDataAuto, repository.getDistinctCoffeeBeans().map { it.coffeeBean })
            setSuggestions(coffeeRoastDataAuto, repository.getDistinctCoffeeRoasters().map { it.coffeeRoaster })
            setSuggestions(coffeeGrinderDataAuto, repository.getDistinctGrinders().map { it.coffeeGrinder })
            setSuggestions(coffeeGrinderLevelAuto, repository.getDistinctGrinderLevels().map { it.coffeeGrinderLevel })
            setSuggestions(gadgetNameAuto, repository.getDistinctGadgets().map { it.gadgetName })
            setSuggestions(waterTempAuto, repository.getDistinctWaterTemps().map { it.waterTemp })

            if (brewDataExtra != null) {
                currentExtraId = brewDataExtra.id
                coffeeBeanDataAuto.setText(brewDataExtra.coffeeBean)
                coffeeRoastDataAuto.setText(brewDataExtra.coffeeRoaster)
                coffeeGrinderDataAuto.setText(brewDataExtra.coffeeGrinder)
                coffeeGrinderLevelAuto.setText(brewDataExtra.coffeeGrinderLevel)
                gadgetNameAuto.setText(brewDataExtra.gadgetName)
                waterTempAuto.setText(brewDataExtra.waterTemp)
                extraInfoAuto.setText(brewDataExtra.extraInfo)
                saveButton.text = getString(com.tomatishe.futulacoffeescale.R.string.extra_save_button_alt)
            }
            showRating(brewDataExtra?.rating)

            // Attached only once the stored data is shown, so it can't be overwritten before that
            binding.ratingSlider.addOnChangeListener { _, value, _ ->
                showRating(value.toInt().takeIf { it > 0 })
            }
            saveButton.setOnClickListener { runExtraAction { saveCurrentExtraData() } }
            clearButton.setOnClickListener { runExtraAction { deleteCurrentExtraData() } }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}