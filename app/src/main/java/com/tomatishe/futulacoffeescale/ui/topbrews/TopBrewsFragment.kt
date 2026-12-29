package com.tomatishe.futulacoffeescale.ui.topbrews

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.tomatishe.futulacoffeescale.Dependencies
import com.tomatishe.futulacoffeescale.RatedBrewTuple
import com.tomatishe.futulacoffeescale.databinding.FragmentTopBrewsBinding
import com.tomatishe.futulacoffeescale.databinding.ItemRatedBrewBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TopBrewsAdapter : RecyclerView.Adapter<TopBrewsAdapter.TopBrewsViewHolder>() {

    var data: List<RatedBrewTuple> = emptyList()
    var onItemClick: (Long) -> Unit = {}

    class TopBrewsViewHolder(val binding: ItemRatedBrewBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TopBrewsViewHolder {
        val binding = ItemRatedBrewBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return TopBrewsViewHolder(binding)
    }

    override fun getItemCount() = data.size

    // The stopwatch stores "MM:SS:L"; show it as "MM:SS.L" like the other screens
    private fun formatTime(time: String): String =
        if (time.count { it == ':' } == 2) {
            time.substringBeforeLast(':') + "." + time.substringAfterLast(':')
        } else {
            time
        }

    override fun onBindViewHolder(holder: TopBrewsViewHolder, position: Int) {
        val item = data[position]
        holder.binding.ratingBadge.text = "★${item.rating}"
        holder.binding.dateText.text =
            SimpleDateFormat("dd MMM yyyy  HH:mm", Locale.getDefault())
                .format(Date(item.brewDate))
        holder.binding.beanText.text = item.coffeeBean?.takeIf { it.isNotBlank() } ?: "—"
        holder.binding.statsText.text =
            "%.1f %s · %.1f %s · %s".format(
                item.weightRecord, item.weightUnit,
                item.doseRecord, item.weightUnit,
                formatTime(item.timeString)
            )
        holder.itemView.setOnClickListener { onItemClick(item.id) }
    }
}

class TopBrewsFragment : Fragment() {

    private var _binding: FragmentTopBrewsBinding? = null
    private val binding get() = _binding!!

    private val adapter = TopBrewsAdapter()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTopBrewsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.topBrewsList.layoutManager = LinearLayoutManager(requireContext())
        binding.topBrewsList.adapter = adapter

        adapter.onItemClick = { id ->
            val bundle = Bundle().apply { putLong("historyRecordId", id) }
            findNavController().navigate(
                com.tomatishe.futulacoffeescale.R.id.action_nav_top_brews_to_nav_history_info,
                bundle
            )
        }

        viewLifecycleOwner.lifecycleScope.launch {
            val brews = Dependencies.weightRecordRepository.getBrewsSortedByRating()
            adapter.data = brews
            adapter.notifyDataSetChanged()
            binding.emptyText.isVisible = brews.isEmpty()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
