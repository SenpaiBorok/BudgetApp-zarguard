package vcmsa.projects.zarguard

import ExpenseItem
import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.util.Calendar

class ExpenseReportDetailFragment : Fragment(R.layout.fragment_expense_report_detail) {

    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference
    private lateinit var categoryTitle: TextView
    private lateinit var totalSpentText: TextView
    private lateinit var expenseRecycler: RecyclerView
    private lateinit var filterDateEditText: EditText
    private lateinit var adapter: ExpenseItemAdapter
    private val expenseList = mutableListOf<ExpenseItem>()

    private var selectedDate: String? = null
    private var category: String? = null

    companion object {
        private const val ARG_CATEGORY = "category_name"
        private const val ARG_DATE = "selected_date"

        fun newInstance(category: String, date: String? = null): ExpenseReportDetailFragment {
            val fragment = ExpenseReportDetailFragment()
            val args = Bundle()
            args.putString(ARG_CATEGORY, category)
            date?.let { args.putString(ARG_DATE, it) }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().getReference("users")

        categoryTitle = view.findViewById(R.id.categoryTitle)
        totalSpentText = view.findViewById(R.id.totalSpentText)
        expenseRecycler = view.findViewById(R.id.expenseRecycler)
        filterDateEditText = view.findViewById(R.id.filterDateEditText)

        category = arguments?.getString(ARG_CATEGORY)
        selectedDate = arguments?.getString(ARG_DATE)

        categoryTitle.text = "Category: $category"
        selectedDate?.let {
            filterDateEditText.setText(it)
        }

        adapter = ExpenseItemAdapter(expenseList)
        expenseRecycler.layoutManager = LinearLayoutManager(requireContext())
        expenseRecycler.adapter = adapter

        setupDatePicker()
        category?.let { loadExpenses(it) }
    }

    private fun setupDatePicker() {
        filterDateEditText.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    val dateStr = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year)
                    filterDateEditText.setText(dateStr)
                    selectedDate = dateStr
                    category?.let { loadExpenses(it) }
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun loadExpenses(categoryName: String) {
        val uid = auth.currentUser?.uid ?: return
        val expensesRef = database.child(uid).child("expenses")

        expensesRef.orderByChild("category").equalTo(categoryName)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    expenseList.clear()
                    var total = 0.0

                    for (expense in snapshot.children) {
                        val date = expense.child("date").getValue(String::class.java) ?: continue
                        if (selectedDate != null && selectedDate != date) continue

                        val merchant = expense.child("merchant").getValue(String::class.java) ?: ""
                        val amount = expense.child("amount").getValue(Double::class.java) ?: 0.0
                        val imagePath = expense.child("localImagePath").getValue(String::class.java)

                        expenseList.add(ExpenseItem(merchant, amount, date, imagePath))
                        total += amount
                    }

                    adapter.notifyDataSetChanged()
                    totalSpentText.text = "Total Spent: R%.2f".format(total)
                }

                override fun onCancelled(error: DatabaseError) {

                }
            })
    }
}
