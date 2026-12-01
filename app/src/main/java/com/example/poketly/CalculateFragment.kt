package com.example.poketly


import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

class CalculateFragment : Fragment(R.layout.fragment_calculate) {

    private var selectedDate: LocalDate? = null
    private val dateFmt = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // cari semua widget guna id dalam XML
        val tilBalance = view.findViewById<TextInputLayout>(R.id.tilBalance)
        val tilFixed = view.findViewById<TextInputLayout>(R.id.tilFixed)
        val tilSpent = view.findViewById<TextInputLayout>(R.id.tilSpent)
        val etBalance = view.findViewById<TextInputEditText>(R.id.etBalance)
        val etFixed = view.findViewById<TextInputEditText>(R.id.etFixed)
        val etSpent = view.findViewById<TextInputEditText>(R.id.etSpent)
        val btnDate = view.findViewById<MaterialButton>(R.id.btnDate)
        val tvDateError = view.findViewById<TextView>(R.id.tvDateError)
        val switchSaving = view.findViewById<MaterialSwitch>(R.id.switchSaving)
        val card = view.findViewById<MaterialCardView>(R.id.cardResult)
        val tvStatus = view.findViewById<TextView>(R.id.tvStatus)
        val tvDays = view.findViewById<TextView>(R.id.tvDays)
        val tvDaily = view.findViewById<TextView>(R.id.tvDaily)
        val tvRemaining = view.findViewById<TextView>(R.id.tvRemaining)
        val tvEmergency = view.findViewById<TextView>(R.id.tvEmergency)
        val tvNewBudget = view.findViewById<TextView>(R.id.tvNewBudget)
        val tvNotice = view.findViewById<TextView>(R.id.tvNotice)

        // ---- date picker ----
        btnDate.setOnClickListener {
            val picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.btn_pick_date)
                .build()
            picker.addOnPositiveButtonClickListener { millis ->
                selectedDate = Instant.ofEpochMilli(millis)
                    .atZone(ZoneOffset.UTC).toLocalDate()
                btnDate.text = "Next income date: ${selectedDate!!.format(dateFmt)}"
                tvDateError.visibility = View.GONE
            }
            picker.show(parentFragmentManager, "datePicker")
        }

        // ---- butang Calculate ----
        view.findViewById<MaterialButton>(R.id.btnCalculate).setOnClickListener {
            try {
                val today = LocalDate.now()

                // 1) validate
                val v = BudgetCalculator.validate(
                    etBalance.text?.toString(), etFixed.text?.toString(),
                    etSpent.text?.toString(), selectedDate, today
                )
                tilBalance.error = v.balanceError
                tilFixed.error = v.fixedError
                tilSpent.error = v.spentError
                tvDateError.text = v.dateError
                tvDateError.visibility = if (v.dateError != null) View.VISIBLE else View.GONE

                if (!v.isValid) {
                    card.visibility = View.GONE
                    return@setOnClickListener
                }

                // 2) ambil nilai (selamat sebab dah validate)
                val balance = BudgetCalculator.parseAmount(etBalance.text.toString())!!
                val fixed = BudgetCalculator.parseAmount(etFixed.text.toString())!!
                val spent = BudgetCalculator.parseAmount(etSpent.text.toString())!!
                val days = BudgetCalculator.daysUntil(today, selectedDate!!)

                // 3) kira
                val r = BudgetCalculator.calculate(
                    balance, fixed, days, spent, switchSaving.isChecked
                )

                // 4) papar output
                tvStatus.text = "Status: ${r.status.label}"
                tvStatus.setTextColor(
                    ContextCompat.getColor(
                        requireContext(), when (r.status) {
                            BudgetStatus.SAFE -> R.color.status_safe
                            BudgetStatus.BE_CAREFUL -> R.color.status_careful
                            BudgetStatus.EXCEEDED -> R.color.status_exceeded
                        }
                    )
                )
                tvDays.text = "Days until next income: $days"
                tvDaily.text = "Safe daily budget: ${BudgetCalculator.money(r.dailyBudget)}"
                tvRemaining.text = if (r.remainingToday >= 0)
                    "Remaining for today: ${BudgetCalculator.money(r.remainingToday)}"
                else
                    "Over today's budget by: ${BudgetCalculator.money(-r.remainingToday)}"

                if (r.emergencyFund != null) {
                    tvEmergency.text = "Emergency fund set aside: ${BudgetCalculator.money(r.emergencyFund)}"
                    tvEmergency.visibility = View.VISIBLE
                } else {
                    tvEmergency.visibility = View.GONE
                }

                if (r.status == BudgetStatus.EXCEEDED) {
                    tvNewBudget.text = if (r.newBudget != null)
                        "New daily budget for the next ${days - 1} day(s): ${BudgetCalculator.money(r.newBudget)}"
                    else
                        "No days left after today to re-plan the budget."
                    tvNewBudget.visibility = View.VISIBLE
                } else {
                    tvNewBudget.visibility = View.GONE
                }

                val notes = mutableListOf<String>()
                if (r.isLastDay) notes.add("Last day before your next income.")
                if (r.onlyCoversFixedCosts) notes.add("Warning: your balance only covers your fixed costs.")
                tvNotice.text = notes.joinToString("\n")
                tvNotice.visibility = if (notes.isEmpty()) View.GONE else View.VISIBLE

                card.visibility = View.VISIBLE

                // 5) simpan rekod terakhir yang valid (SharedPreferences)
                RecordStore.save(
                    requireContext(),
                    SavedRecord(
                        balance, fixed, selectedDate!!.toEpochDay(), spent,
                        switchSaving.isChecked, days, r.dailyBudget, r.remainingToday,
                        r.status.label, r.emergencyFund, r.newBudget, System.currentTimeMillis()
                    )
                )
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Something went wrong. Please check your inputs.", Toast.LENGTH_LONG).show()
            }
        }

        // ---- butang Reset ----
        view.findViewById<MaterialButton>(R.id.btnReset).setOnClickListener {
            etBalance.setText(""); etFixed.setText(""); etSpent.setText("")
            tilBalance.error = null; tilFixed.error = null; tilSpent.error = null
            tvDateError.visibility = View.GONE
            switchSaving.isChecked = false
            selectedDate = null
            btnDate.setText(R.string.btn_pick_date)
            card.visibility = View.GONE
        }

        // ---- butang Share ----
        view.findViewById<MaterialButton>(R.id.btnShare).setOnClickListener {
            ShareUtil.shareRecord(requireContext(), RecordStore.load(requireContext()))
        }
    }
}