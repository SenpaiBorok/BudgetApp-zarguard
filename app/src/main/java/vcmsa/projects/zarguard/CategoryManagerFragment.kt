package vcmsa.projects.zarguard

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.View
import android.widget.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class CategoryManagerFragment : Fragment(R.layout.fragment_category_manager) {

    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference
    private lateinit var categorySpinner: Spinner
    private lateinit var newCategoryName: EditText
    private lateinit var newCategoryLimit: EditText
    private lateinit var addButton: Button
    private lateinit var deleteButton: Button
    private lateinit var txtRemainingBudget: TextView

    private var categoryMap = mutableMapOf<String, Double>()
    private var totalBudget: Double = 0.0

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().reference.child("users")
        val uid = auth.currentUser?.uid ?: return

        // UI Elements
        categorySpinner = view.findViewById(R.id.categorySpinner)
        newCategoryName = view.findViewById(R.id.newCategoryName)
        newCategoryLimit = view.findViewById(R.id.newCategoryLimit)
        addButton = view.findViewById(R.id.addCategoryBtn)
        deleteButton = view.findViewById(R.id.deleteCategoryBtn)
        txtRemainingBudget = view.findViewById(R.id.txtRemainingBudget)

        loadBudgetAndCategories(uid)

        addButton.setOnClickListener {
            val name = newCategoryName.text.toString().trim()
            val limit = newCategoryLimit.text.toString().trim().toDoubleOrNull()

            if (name.isNotEmpty() && limit != null) {
                val totalLimit = categoryMap.values.sum() + limit
                if (totalLimit > totalBudget) {
                    Toast.makeText(context, "Cannot add. Total exceeds your budget (R$totalBudget)", Toast.LENGTH_LONG).show()
                } else {
                    categoryMap[name] = limit
                    saveCategories(uid)
                }
            } else {
                Toast.makeText(context, "Enter valid name and limit", Toast.LENGTH_SHORT).show()
            }
        }

        deleteButton.setOnClickListener {
            val selected = categorySpinner.selectedItem?.toString() ?: return@setOnClickListener
            categoryMap.remove(selected)
            saveCategories(uid)
        }
    }

    private fun loadBudgetAndCategories(uid: String) {
        val userRef = database.child(uid)

        userRef.child("budget").get().addOnSuccessListener { budgetSnap ->
            totalBudget = budgetSnap.getValue(Double::class.java) ?: 0.0

            userRef.child("categories").addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    categoryMap.clear()
                    for (child in snapshot.children) {
                        val name = child.key ?: continue
                        val limit = child.getValue(Double::class.java) ?: 0.0
                        categoryMap[name] = limit
                    }
                    updateSpinner()
                    updateRemainingBudget()
                    addButton.isEnabled = true
                    deleteButton.isEnabled = true
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(context, "Failed to load categories", Toast.LENGTH_SHORT).show()
                }
            })

        }.addOnFailureListener {
            Toast.makeText(context, "Failed to load budget", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateRemainingBudget() {
        val totalUsed = categoryMap.values.sum()
        val remaining = totalBudget - totalUsed
        val formatted = String.format("Remaining Budget: R%.2f", remaining)
        txtRemainingBudget.text = formatted
    }

    private fun updateSpinner() {
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categoryMap.keys.toList())
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = adapter
    }

    private fun saveCategories(uid: String) {
        database.child(uid).child("categories").setValue(categoryMap).addOnSuccessListener {
            Toast.makeText(context, "Categories updated", Toast.LENGTH_SHORT).show()
            updateSpinner()
            updateRemainingBudget()
        }
    }
}
