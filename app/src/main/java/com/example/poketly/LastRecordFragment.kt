
package com.example.poketly
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class LastRecordFragment : Fragment(R.layout.fragment_last_record) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val tvRecord = view.findViewById<TextView>(R.id.tvRecord)
        val tvEmpty = view.findViewById<TextView>(R.id.tvEmpty)
        val btnShare = view.findViewById<MaterialButton>(R.id.btnShareLast)

        val r = RecordStore.load(requireContext())
        if (r == null) {
            tvEmpty.visibility = View.VISIBLE
            tvRecord.visibility = View.GONE
            btnShare.visibility = View.GONE
            return
        }

        val nextDate = LocalDate.ofEpochDay(r.nextIncomeEpochDay)
            .format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH))
        val m = BudgetCalculator::money

        val sb = StringBuilder()
        sb.appendLine("Calculated: ${r.timeText()}")
        sb.appendLine()
        sb.appendLine("INPUTS")
        sb.appendLine("Current balance: ${m(r.balance)}")
        sb.appendLine("Fixed costs: ${m(r.fixedCosts)}")
        sb.appendLine("Next income date: $nextDate")
        sb.appendLine("Today's spending: ${m(r.spent)}")
        sb.appendLine("Saving mode: ${if (r.savingMode) "On" else "Off"}")
        sb.appendLine()
        sb.appendLine("RESULTS")
        sb.appendLine("Days remaining: ${r.daysRemaining}")
        sb.appendLine("Safe daily budget: ${m(r.dailyBudget)}")
        sb.appendLine("Remaining for today: ${m(r.remainingToday)}")
        sb.appendLine("Status: ${r.status}")
        r.emergencyFund?.let { sb.appendLine("Emergency fund: ${m(it)}") }
        r.newBudget?.let { sb.appendLine("New budget: ${m(it)}") }
        tvRecord.text = sb.toString().trimEnd()

        btnShare.setOnClickListener { ShareUtil.shareRecord(requireContext(), r) }
    }
}