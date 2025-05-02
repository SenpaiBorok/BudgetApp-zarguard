package vcmsa.projects.zarguard

import CategorySummary
import android.app.DatePickerDialog
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class expense_list : Fragment(R.layout.fragment_expense_list) {

    private lateinit var budgetText: TextView
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference
    private lateinit var categoryRecycler: RecyclerView
    private lateinit var totalExpensesText: TextView
    private lateinit var fromDateEditText: EditText
    private lateinit var toDateEditText: EditText
    private lateinit var applyFilterButton: Button
    private val categoryList = mutableListOf<CategorySummary>()
    private lateinit var adapter: CategoryAdapter

    private var fromDate: Date? = null
    private var toDate: Date? = null
    private val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        budgetText = view.findViewById(R.id.monthlyBudgetText)
        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().getReference("users")

        val uid = auth.currentUser?.uid ?: return
        database.child(uid).child("budget").get().addOnSuccessListener { snapshot ->
            val budget = snapshot.getValue(Double::class.java)
            if (budget != null) {
                budgetText.text = "Monthly Budget: R%.2f".format(budget)
            } else {
                budgetText.text = "Monthly Budget: Not Set"
            }
        }.addOnFailureListener {
            budgetText.text = "Failed to load budget"
        }

        categoryRecycler = view.findViewById(R.id.categoryRecyclerView)
        totalExpensesText = view.findViewById(R.id.totalExpensesText)
        fromDateEditText = view.findViewById(R.id.fromDateEditText)
        toDateEditText = view.findViewById(R.id.toDateEditText)
        applyFilterButton = view.findViewById(R.id.applyFilterButton)

        adapter = CategoryAdapter(categoryList) { selectedCategory ->
            val fragment = ExpenseReportDetailFragment.newInstance(selectedCategory.name)
            parentFragmentManager.beginTransaction()
                .replace(R.id.frameLayout, fragment)
                .addToBackStack(null)
                .commit()
        }

        categoryRecycler.layoutManager = LinearLayoutManager(requireContext())
        categoryRecycler.adapter = adapter

        setupDatePickers()
        applyFilterButton.setOnClickListener {
            loadCategoryData(fromDate, toDate)
        }

        loadCategoryData() // Load without filter initially
    }

    private fun setupDatePickers() {
        val calendar = Calendar.getInstance()

        fun showDatePicker(target: EditText, onDatePicked: (Date) -> Unit) {
            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    calendar.set(year, month, day)
                    val selected = calendar.time
                    target.setText(sdf.format(selected))
                    onDatePicked(selected)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        fromDateEditText.setOnClickListener {
            showDatePicker(fromDateEditText) { fromDate = it }
        }

        toDateEditText.setOnClickListener {
            showDatePicker(toDateEditText) { toDate = it }
        }
    }

    private fun loadCategoryData(from: Date? = null, to: Date? = null) {
        val uid = auth.currentUser?.uid ?: return
        val userRef = database.child(uid)

        userRef.child("categories").get().addOnSuccessListener { categorySnap ->
            categoryList.clear()
            val tempList = mutableListOf<CategorySummary>()
            var totalAll = 0.0
            var processedCount = 0
            val totalCount = categorySnap.childrenCount.toInt()

            for (categoryNode in categorySnap.children) {
                val name = categoryNode.key ?: continue
                val limit = categoryNode.getValue(Double::class.java) ?: 0.0

                userRef.child("expenses").orderByChild("category").equalTo(name)
                    .addListenerForSingleValueEvent(object : ValueEventListener {
                        override fun onDataChange(snapshot: DataSnapshot) {
                            var totalSpent = 0.0
                            for (expense in snapshot.children) {
                                val amt = expense.child("amount").getValue(Double::class.java) ?: 0.0
                                val dateStr = expense.child("date").getValue(String::class.java)
                                val date = try {
                                    dateStr?.let { sdf.parse(it) }
                                } catch (e: Exception) {
                                    null
                                }

                                if (date != null) {
                                    if (from != null && date.before(from)) continue
                                    if (to != null && date.after(to)) continue
                                }

                                totalSpent += amt
                            }

                            val summary = CategorySummary(name, limit, totalSpent)
                            tempList.add(summary)
                            totalAll += totalSpent
                            processedCount++

                            if (processedCount == totalCount) {
                                categoryList.clear()
                                categoryList.addAll(tempList)
                                adapter.notifyDataSetChanged()
                                totalExpensesText.text = "Total Expenses: R%.2f".format(totalAll)
                            }
                        }

                        override fun onCancelled(error: DatabaseError) {}
                    })
            }
        }
    }
}
