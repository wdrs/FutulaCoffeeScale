package com.tomatishe.futulacoffeescale.ui.statistics

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.tomatishe.futulacoffeescale.BrewCountByPeriod
import com.tomatishe.futulacoffeescale.Dependencies
import com.tomatishe.futulacoffeescale.R
import com.tomatishe.futulacoffeescale.databinding.FragmentStatisticsBinding
import com.tomatishe.futulacoffeescale.databinding.ItemStatisticsRowBinding
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

class StatisticsAdapter : RecyclerView.Adapter<StatisticsAdapter.StatisticsViewHolder>() {

    var data: List<BrewCountByPeriod> = emptyList()
    var formatter: (String) -> String = { it }

    class StatisticsViewHolder(val binding: ItemStatisticsRowBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StatisticsViewHolder {
        val binding = ItemStatisticsRowBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return StatisticsViewHolder(binding)
    }

    override fun getItemCount() = data.size

    override fun onBindViewHolder(holder: StatisticsViewHolder, position: Int) {
        val item = data[position]
        val max = data.maxOfOrNull { it.brewCount } ?: 1
        holder.binding.periodText.text = formatter(item.period)
        holder.binding.countText.text =
            holder.itemView.context.resources.getQuantityString(
                R.plurals.stats_brew_count, item.brewCount, item.brewCount
            )
        holder.binding.brewBar.max = max
        holder.binding.brewBar.progress = item.brewCount
    }
}

class StatisticsFragment : Fragment() {

    private var _binding: FragmentStatisticsBinding? = null
    private val binding get() = _binding!!

    private val adapter = StatisticsAdapter()

    private var dayData: List<BrewCountByPeriod> = emptyList()
    private var weekData: List<BrewCountByPeriod> = emptyList()
    private var monthData: List<BrewCountByPeriod> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStatisticsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.statisticsList.layoutManager = LinearLayoutManager(requireContext())
        binding.statisticsList.adapter = adapter

        binding.periodChipGroup.setOnCheckedStateChangeListener { _, _ -> updateList() }

        viewLifecycleOwner.lifecycleScope.launch {
            val total = Dependencies.weightRecordRepository.getTotalBrewCount()
            dayData = Dependencies.weightRecordRepository.getBrewCountByDay()
            weekData = Dependencies.weightRecordRepository.getBrewCountByWeek()
            monthData = Dependencies.weightRecordRepository.getBrewCountByMonth()

            binding.totalCountText.text = total.toString()
            updateList()
        }
    }

    private fun updateList() {
        when (binding.periodChipGroup.checkedChipId) {
            R.id.chipWeek -> {
                adapter.data = weekData
                adapter.formatter = ::formatWeek
            }
            R.id.chipMonth -> {
                adapter.data = monthData
                adapter.formatter = ::formatMonth
            }
            else -> {
                adapter.data = dayData
                adapter.formatter = ::formatDay
            }
        }
        adapter.notifyDataSetChanged()
    }

    private fun formatDay(period: String): String {
        return try {
            val date = LocalDate.parse(period, DateTimeFormatter.ISO_LOCAL_DATE)
            val day = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
            val month = date.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())
            "$day, $month ${date.dayOfMonth}"
        } catch (e: Exception) {
            period
        }
    }

    private fun formatWeek(period: String): String {
        return try {
            val monday = LocalDate.parse(period, DateTimeFormatter.ISO_LOCAL_DATE)
            val sunday = monday.plusDays(6)
            val dayMonth = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())
            val dayMonthYear = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())
            "${monday.format(dayMonth)} – ${sunday.format(dayMonthYear)}"
        } catch (e: Exception) {
            period
        }
    }

    private fun formatMonth(period: String): String {
        return try {
            val date = LocalDate.parse("$period-01", DateTimeFormatter.ISO_LOCAL_DATE)
            val month = date.month.getDisplayName(TextStyle.FULL, Locale.getDefault())
                .replaceFirstChar { it.uppercase() }
            "$month ${date.year}"
        } catch (e: Exception) {
            period
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
