package vcmsa.projects.zarguard

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class DashboardFragment : Fragment(R.layout.fragment_dashboard) {

    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference

    private lateinit var greetingTextView: TextView
    private lateinit var budgetEditText: EditText
    private lateinit var categoriesLayout: LinearLayout
    private lateinit var addCategoryButton: Button
    private lateinit var saveBudgetButton: Button
    private lateinit var skipButton: Button

    private val categoryViews = mutableListOf<View>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().reference.child("users")

        greetingTextView = view.findViewById(R.id.greetingTextView)
        budgetEditText = view.findViewById(R.id.budgetEditText)
        categoriesLayout = view.findViewById(R.id.categoriesLayout)
        addCategoryButton = view.findViewById(R.id.addCategoryButton)
        saveBudgetButton = view.findViewById(R.id.saveBudgetButton)
        skipButton = view.findViewById(R.id.skipButton)

        val currentUser = auth.currentUser
        if (currentUser != null) {
            checkSetupStatus(currentUser.uid)
        }

        addCategoryButton.setOnClickListener {
            addCategoryInputView()
        }

        saveBudgetButton.setOnClickListener {
            saveBudgetAndCategories()
        }

        skipButton.setOnClickListener {
            markSetupComplete()
        }
    }

    private fun checkSetupStatus(uid: String) {
        database.child(uid).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val hasSetup = snapshot.child("hasCompletedSetup").getValue(Boolean::class.java) ?: false
                if (hasSetup) {
                    goToHome()
                } else {
                    showBudgetSetup()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("DashboardFragment", "Database error: ${error.message}")
                goToHome()
            }
        })
    }

    private fun showBudgetSetup() {
        greetingTextView.text = "Welcome New User! Set up your budget"
        budgetEditText.visibility = View.VISIBLE
        categoriesLayout.visibility = View.VISIBLE
        addCategoryButton.visibility = View.VISIBLE
        saveBudgetButton.visibility = View.VISIBLE
        skipButton.visibility = View.VISIBLE
    }

    private fun markSetupComplete() {
        val uid = auth.currentUser?.uid ?: return
        database.child(uid).child("hasCompletedSetup").setValue(true)
        goToHome()
    }

    private fun goToHome() {
        (activity as? MainActivity)?.loadFragment(expense_list())
    }

    private fun addCategoryInputView() {
        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 8, 0, 8)
            }
            weightSum = 2f
        }

        val nameEditText = EditText(requireContext()).apply {
            hint = "Category Name"
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setBackgroundResource(android.R.drawable.edit_text)
            setPadding(12, 12, 12, 12)
        }

        val limitEditText = EditText(requireContext()).apply {
            hint = "Limit Amount"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(8, 0, 0, 0)
            }
            setBackgroundResource(android.R.drawable.edit_text)
            setPadding(12, 12, 12, 12)
        }

        container.addView(nameEditText)
        container.addView(limitEditText)

        categoriesLayout.addView(container)
        categoryViews.add(container)
    }

    private fun saveBudgetAndCategories() {
        val currentUser = auth.currentUser ?: return
        val uid = currentUser.uid

        val budgetAmount = budgetEditText.text.toString().trim().toDoubleOrNull()
        if (budgetAmount == null || budgetAmount <= 0) {
            Toast.makeText(context, "Please enter a valid budget", Toast.LENGTH_SHORT).show()
            return
        }

        val categories = getCategoriesFromInput()
        if (categories.isEmpty()) {
            Toast.makeText(context, "Please add at least one category", Toast.LENGTH_SHORT).show()
            return
        }

        val totalCategoryLimit = categories.values.sum()
        if (totalCategoryLimit > budgetAmount) {
            Toast.makeText(context, "Total category limits (R$totalCategoryLimit) exceed your budget (R$budgetAmount)", Toast.LENGTH_LONG).show()
            return
        }

        val userRef = database.child(uid)
        userRef.child("budget").setValue(budgetAmount)
        userRef.child("categories").setValue(categories)
        userRef.child("hasCompletedSetup").setValue(true)
            .addOnSuccessListener {
                Toast.makeText(context, "Budget and Categories saved!", Toast.LENGTH_SHORT).show()
                goToHome()
            }
            .addOnFailureListener { error ->
                Toast.makeText(context, "Save failed: ${error.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun getCategoriesFromInput(): Map<String, Double> {
        val categories = mutableMapOf<String, Double>()
        for (container in categoryViews) {
            if (container is LinearLayout && container.childCount == 2) {
                val nameEditText = container.getChildAt(0) as? EditText
                val limitEditText = container.getChildAt(1) as? EditText

                val categoryName = nameEditText?.text.toString().trim()
                val categoryLimit = limitEditText?.text.toString().trim().toDoubleOrNull()

                if (categoryName.isNotEmpty() && categoryLimit != null) {
                    categories[categoryName] = categoryLimit
                }
            }
        }
        return categories
    }

    override fun onDestroyView() {
        super.onDestroyView()
        categoryViews.clear()
    }
}
