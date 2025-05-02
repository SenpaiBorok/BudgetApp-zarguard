package vcmsa.projects.zarguard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class settings : Fragment() {

    private lateinit var budgetEditText: EditText
    private lateinit var updateBudgetButton: Button
    private lateinit var resetMonthButton: Button
    private lateinit var clearDataButton: Button
    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()

        budgetEditText = view.findViewById(R.id.budgetEditText)
        updateBudgetButton = view.findViewById(R.id.saveBudgetButton)
        resetMonthButton = view.findViewById(R.id.resetMonthButton)
        clearDataButton = view.findViewById(R.id.clearDataButton)

        updateBudgetButton.setOnClickListener { updateBudget() }
        resetMonthButton.setOnClickListener { resetMonth() }
        clearDataButton.setOnClickListener { clearAllData() }
    }

    private fun updateBudget() {
        val newBudget = budgetEditText.text.toString().trim().toDoubleOrNull()
        if (newBudget == null || newBudget <= 0) {
            Toast.makeText(context, "Enter a valid budget", Toast.LENGTH_SHORT).show()
            return
        }

        val uid = auth.currentUser?.uid ?: return
        val userRef = FirebaseDatabase.getInstance().getReference("users").child(uid)
        userRef.child("budget").setValue(newBudget)
            .addOnSuccessListener {
                Toast.makeText(context, "Budget updated", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(context, "Failed to update budget", Toast.LENGTH_SHORT).show()
            }
    }

    private fun resetMonth() {
        val uid = auth.currentUser?.uid ?: return
        val userRef = FirebaseDatabase.getInstance().getReference("users").child(uid)

        userRef.child("expenses").removeValue()
            .addOnSuccessListener {
                Toast.makeText(context, "Month reset. Expenses cleared.", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(context, "Failed to reset", Toast.LENGTH_SHORT).show()
            }
    }

    private fun clearAllData() {
        val uid = auth.currentUser?.uid ?: return
        val userRef = FirebaseDatabase.getInstance().getReference("users").child(uid)

        userRef.removeValue()
            .addOnSuccessListener {
                Toast.makeText(context, "All data cleared.", Toast.LENGTH_SHORT).show()
                FirebaseAuth.getInstance().signOut()
                (activity as MainActivity).loadFragment(SplashFragment())
            }
            .addOnFailureListener {
                Toast.makeText(context, "Failed to clear data", Toast.LENGTH_SHORT).show()
            }
    }
}
